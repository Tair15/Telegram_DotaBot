package com.example.dotaskib_bot.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

@Configuration
public class OpenDotaConfig {

    @Bean
    public RestClient openDotaRestClient(){
        return RestClient.builder()
                .baseUrl("https://api.opendota.com/api")
                .build();
    }
}
