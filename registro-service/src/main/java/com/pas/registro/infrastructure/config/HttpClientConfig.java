package com.pas.registro.infrastructure.config;

import org.springframework.boot.autoconfigure.web.client.RestClientBuilderConfigurer;
import org.springframework.cloud.client.loadbalancer.LoadBalanced;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.web.client.RestClient;
import com.pas.registro.adapter.out.http.GestaoAuthProxy;
import org.springframework.web.client.support.RestClientAdapter;
import org.springframework.web.service.invoker.HttpServiceProxyFactory;

@Configuration
public class HttpClientConfig {

    @Bean
    @LoadBalanced
    RestClient.Builder loadBalancedRestClientBuilder(
            RestClientBuilderConfigurer configurer) {
        return configurer.configure(RestClient.builder());
    }

    @Bean
    @Primary
    RestClient.Builder restClientBuilder(
            RestClientBuilderConfigurer configurer) {
        return configurer.configure(RestClient.builder());
    }

    @Bean
    RestClient gestaoRestClient(
            @LoadBalanced RestClient.Builder builder) {

        var factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(1000);
        factory.setReadTimeout(5000);

        return builder.clone()
                .baseUrl("http://planos-voo-backend")
                .requestFactory(factory)
                .build();
    }

    @Bean
    GestaoAuthProxy gestaoAuthProxy(RestClient gestaoRestClient) {
        return HttpServiceProxyFactory
                .builderFor(RestClientAdapter.create(gestaoRestClient))
                .build()
                .createClient(GestaoAuthProxy.class);
    }
}