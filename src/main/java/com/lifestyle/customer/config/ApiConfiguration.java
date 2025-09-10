package com.lifestyle.customer.config;


import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.HttpClients;
import org.modelmapper.ModelMapper;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.HttpComponentsClientHttpRequestFactory;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.client.RestTemplate;


@Configuration
    public class ApiConfiguration {

        @Bean
        public ModelMapper modelMapper() {
            return new ModelMapper();
        }

        @Bean
        public PasswordEncoder passwordEncoder() {
            return new BCryptPasswordEncoder();
        }

//    @Bean
//    public RestTemplate restTemplate() {
//        // Create HttpClient (4.x)
//        CloseableHttpClient httpClient = HttpClients.custom()
//                .disableCookieManagement()
//                .build();
//
//        // Wrap in factory
//        HttpComponentsClientHttpRequestFactory factory;
//        factory = new HttpComponentsClientHttpRequestFactory(httpClient);
//
//        factory.setConnectTimeout(40_000);   // 40s
//        factory.setReadTimeout(180_000);     // 180s
//        factory.setConnectionRequestTimeout(60_000); // 60s
//
//        // RestTemplate with factory
//        return new RestTemplate(factory);
//    }

    @Bean
    public RestTemplate restTemplate() {
        return new RestTemplate();
        }

    }

