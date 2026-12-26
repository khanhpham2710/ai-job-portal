package com.khanh.job.config;

import com.khanh.job.common.CommonAppProperties;
import com.khanh.job.common.FeignJwtInterceptor;
import com.khanh.job.common.QueryModelResolver;
import com.khanh.job.common.ServiceNames;
import com.khanh.job.exception.ErrorResponse;
import com.khanh.job.exception.FeignErrorDecoder;
import com.khanh.job.exception.GlobalExceptionHandler;
import com.khanh.job.exception.RemoteServiceException;
import com.khanh.job.security.JwtAuthenticationFilter;
import com.khanh.job.security.JwtAuthenticator;
import com.khanh.job.transaction.TransactionHandler;
import com.khanh.job.utils.AuthTokenHolder;
import com.khanh.job.utils.ErrorMessageResolver;
import feign.RequestInterceptor;
import feign.codec.ErrorDecoder;
import io.github.resilience4j.circuitbreaker.CircuitBreaker;
import io.github.resilience4j.circuitbreaker.CircuitBreakerConfig;
import io.github.resilience4j.circuitbreaker.CircuitBreakerRegistry;
import java.io.IOException;
import java.net.http.HttpClient;
import java.time.Duration;
import java.util.List;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.env.Environment;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.client.ClientHttpRequestFactory;
import org.springframework.http.client.ClientHttpRequestInterceptor;
import org.springframework.http.client.ClientHttpResponse;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.web.client.support.RestClientHttpServiceGroupConfigurer;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;
import org.springframework.web.method.support.HandlerMethodArgumentResolver;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
import tools.jackson.databind.ObjectMapper;

@AutoConfiguration
@EnableMethodSecurity
@EnableConfigurationProperties(HttpClientProperties.class)
public class ApplicationConfiguration implements WebMvcConfigurer {

    @Override
    public void addArgumentResolvers(List<HandlerMethodArgumentResolver> resolvers) {
        resolvers.add(new QueryModelResolver());
    }

    @Bean
    @ConditionalOnMissingBean(CommonAppProperties.class)
    CommonAppProperties commonAppProperties() {
        return new CommonAppProperties();
    }

    @Bean
    @ConditionalOnMissingBean(JwtAuthenticationFilter.class)
    JwtAuthenticator jwtAuthenticator(CommonAppProperties props) {
        return new JwtAuthenticator(props.getSecurity().getJwt());
    }

    @Bean
    @ConditionalOnMissingBean(GlobalExceptionHandler.class)
    GlobalExceptionHandler globalExceptionHandler(Environment environment, ErrorMessageResolver errorMessageResolver) {
        return new GlobalExceptionHandler(environment, errorMessageResolver);
    }

    @Bean
    @ConditionalOnMissingBean(ErrorDecoder.class)
    public ErrorDecoder errorDecoder(ObjectMapper objectMapper) {
        return new FeignErrorDecoder(objectMapper);
    }

    @Bean
    @ConditionalOnMissingBean(RequestInterceptor.class)
    public RequestInterceptor requestInterceptor() {
        return new FeignJwtInterceptor();
    }

    @Bean
    @ConditionalOnProperty(name = "app.http-client.enabled", havingValue = "true", matchIfMissing = true)
    @ConditionalOnMissingBean(RestClientHttpServiceGroupConfigurer.class)
    RestClientHttpServiceGroupConfigurer defaultGroupConfigurer(ObjectMapper objectMapper, HttpClientProperties props) {
        ClientHttpRequestFactory defaultFactory = requestFactory(props.connectTimeout(), props.readTimeout());
        ClientHttpRequestFactory aiFactory = requestFactory(props.connectTimeout(), props.aiReadTimeout());

        CircuitBreakerRegistry registry = CircuitBreakerRegistry.ofDefaults();

        return groups -> groups.forEachClient((group, builder) -> {
            boolean isAi = ServiceNames.AI_SERVICE.equals(group.name());

            CircuitBreakerConfig config = CircuitBreakerConfig.custom()
                    .slidingWindowSize(10)
                    .minimumNumberOfCalls(5)
                    .failureRateThreshold(50)
                    .waitDurationInOpenState(Duration.ofSeconds(30))
                    .permittedNumberOfCallsInHalfOpenState(3)
                    .slowCallDurationThreshold(isAi ? props.aiReadTimeout() : props.readTimeout())
                    .build();
            CircuitBreaker breaker = registry.circuitBreaker(group.name(), config);

            builder.baseUrl("http://" + group.name())
                    .requestFactory(isAi ? aiFactory : defaultFactory)
                    .requestInterceptor(forwardAuthInterceptor())
                    .requestInterceptor(circuitBreakerInterceptor(breaker))
                    .defaultStatusHandler(HttpStatusCode::isError, (request, response) -> {
                        throw handleException(response, objectMapper);
                    });
        });
    }

    private ClientHttpRequestFactory requestFactory(Duration connectTimeout, Duration readTimeout) {
        HttpClient httpClient = HttpClient.newBuilder()
                .version(HttpClient.Version.HTTP_1_1)
                .connectTimeout(connectTimeout)
                .build();
        JdkClientHttpRequestFactory factory = new JdkClientHttpRequestFactory(httpClient);
        factory.setReadTimeout(readTimeout);
        return factory;
    }

    private ClientHttpRequestInterceptor circuitBreakerInterceptor(CircuitBreaker breaker) {
        return (request, body, execution) -> {
            if (!breaker.tryAcquirePermission()) {
                throw new RemoteServiceException(
                        HttpStatus.SERVICE_UNAVAILABLE, breaker.getName() + " is temporarily unavailable");
            }
            long start = breaker.getCurrentTimestamp();
            try {
                ClientHttpResponse response = execution.execute(request, body);
                long duration = breaker.getCurrentTimestamp() - start;
                if (response.getStatusCode().is5xxServerError()) {
                    breaker.onError(
                            duration, breaker.getTimestampUnit(), new IOException("HTTP " + response.getStatusCode()));
                } else {
                    breaker.onSuccess(duration, breaker.getTimestampUnit());
                }
                return response;
            } catch (IOException | RuntimeException e) {
                breaker.onError(breaker.getCurrentTimestamp() - start, breaker.getTimestampUnit(), e);
                throw e;
            }
        };
    }

    private ClientHttpRequestInterceptor forwardAuthInterceptor() {
        return (request, body, execution) -> {
            String auth = RequestContextHolder.getRequestAttributes() instanceof ServletRequestAttributes attrs
                    ? attrs.getRequest().getHeader(HttpHeaders.AUTHORIZATION)
                    : AuthTokenHolder.current();
            if (auth != null && !auth.isBlank()) {
                request.getHeaders().set(HttpHeaders.AUTHORIZATION, auth);
            }
            return execution.execute(request, body);
        };
    }

    private RemoteServiceException handleException(ClientHttpResponse response, ObjectMapper objectMapper)
            throws IOException {
        HttpStatusCode status = response.getStatusCode();
        Object body = null;

        try {
            byte[] bytes = response.getBody().readAllBytes();
            if (bytes.length > 0) {
                ErrorResponse<Object> errorResponse = objectMapper.readValue(
                        bytes,
                        objectMapper.getTypeFactory().constructParametricType(ErrorResponse.class, Object.class));
                body = errorResponse.message();
            }
        } catch (Exception ignored) {
            //
        }

        return new RemoteServiceException(status, body);
    }

    @Configuration(proxyBeanMethods = false)
    @ConditionalOnProperty(name = "spring.datasource.url")
    static class TransactionHandlerConfiguration {

        @Bean
        @ConditionalOnMissingBean(TransactionHandler.class)
        TransactionHandler transactionHandler(PlatformTransactionManager transactionManager) {
            return new TransactionHandler(transactionManager);
        }
    }
}
