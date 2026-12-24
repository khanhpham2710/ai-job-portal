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
import java.io.IOException;
import java.net.http.HttpClient;
import java.time.Duration;
import java.util.List;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;
import org.springframework.core.env.Environment;
import org.springframework.http.HttpHeaders;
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
    @ConditionalOnMissingBean(RestClientHttpServiceGroupConfigurer.class)
    RestClientHttpServiceGroupConfigurer defaultGroupConfigurer(ObjectMapper objectMapper) {
        ClientHttpRequestFactory defaultFactory = requestFactory(Duration.ofSeconds(30));
        ClientHttpRequestFactory aiFactory = requestFactory(Duration.ofMinutes(5));

        return groups -> groups.forEachClient((group, builder) -> builder.baseUrl("http://" + group.name())
                .requestFactory(ServiceNames.AI_SERVICE.equals(group.name()) ? aiFactory : defaultFactory)
                .requestInterceptor(forwardAuthInterceptor())
                .defaultStatusHandler(HttpStatusCode::isError, (request, response) -> {
                    throw handleException(response, objectMapper);
                }));
    }

    private ClientHttpRequestFactory requestFactory(Duration readTimeout) {
        HttpClient httpClient = HttpClient.newBuilder()
                .version(HttpClient.Version.HTTP_1_1)
                .connectTimeout(Duration.ofSeconds(5))
                .build();
        JdkClientHttpRequestFactory factory = new JdkClientHttpRequestFactory(httpClient);
        factory.setReadTimeout(readTimeout);
        return factory;
    }

    private ClientHttpRequestInterceptor forwardAuthInterceptor() {
        return (request, body, execution) -> {
            if (RequestContextHolder.getRequestAttributes() instanceof ServletRequestAttributes attrs) {
                String auth = attrs.getRequest().getHeader(HttpHeaders.AUTHORIZATION);
                if (auth != null && !auth.isBlank()) {
                    request.getHeaders().set(HttpHeaders.AUTHORIZATION, auth);
                }
            } else {
                String auth = AuthTokenHolder.current();
                if (auth != null && !auth.isBlank()) {
                    request.getHeaders().set(HttpHeaders.AUTHORIZATION, auth);
                }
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

    @Bean
    @ConditionalOnMissingBean(TransactionHandler.class)
    @ConditionalOnBean(PlatformTransactionManager.class)
    public TransactionHandler transactionHandler(PlatformTransactionManager platformTransactionManager) {
        return new TransactionHandler(platformTransactionManager);
    }
}
