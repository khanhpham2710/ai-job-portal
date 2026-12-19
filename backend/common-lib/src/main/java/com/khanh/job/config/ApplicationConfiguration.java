package com.khanh.job.config;

import com.khanh.job.common.CommonAppProperties;
import com.khanh.job.common.FeignJwtInterceptor;
import com.khanh.job.common.QueryModelResolver;
import com.khanh.job.exception.FeignErrorDecoder;
import com.khanh.job.exception.GlobalExceptionHandler;
import com.khanh.job.security.JwtAuthenticationFilter;
import com.khanh.job.security.JwtAuthenticator;
import com.khanh.job.utils.ErrorMessageResolver;
import feign.RequestInterceptor;
import feign.codec.ErrorDecoder;
import java.util.List;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;
import org.springframework.core.env.Environment;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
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
}
