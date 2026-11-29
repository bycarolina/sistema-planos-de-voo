package com.pas.planosvoo.infrastructure.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.web.client.RestClientBuilderConfigurer;
import org.springframework.cloud.client.loadbalancer.LoadBalanced;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.web.client.RestClient;
import com.pas.planosvoo.adapter.out.http.CadastroProxy;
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
    RestClient cadastroRestClient(
            @LoadBalanced RestClient.Builder builder,
            @Value("${CADASTRO_SERVICE_PASSWORD:}") String senha) {

        var factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(1000);
        factory.setReadTimeout(5000);

        return builder.clone()
                .baseUrl("http://cadastro-service")
                .requestFactory(factory)
                .defaultHeaders(headers ->
                        headers.setBasicAuth("servico-gestao", senha))
                .build();
    }

    @Bean
    CadastroProxy cadastroProxy(RestClient cadastroRestClient) {
        return HttpServiceProxyFactory
                .builderFor(RestClientAdapter.create(cadastroRestClient))
                .build()
                .createClient(CadastroProxy.class);
    }
}