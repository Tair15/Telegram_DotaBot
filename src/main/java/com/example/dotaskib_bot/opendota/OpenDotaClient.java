package com.example.dotaskib_bot.opendota;


import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;

import java.util.Optional;

@Component
@RequiredArgsConstructor
public class OpenDotaClient {
    private final RestClient openDotaRestClient;

    public Optional<OpenDotaProfile> findPlayer(Long accountId) {
        OpenDotaPlayerResponse response;

        try {
            response = openDotaRestClient.get().uri("/players/{id}", accountId).retrieve().body(OpenDotaPlayerResponse.class);
        } catch (HttpClientErrorException.NotFound e) {
            return Optional.empty();
        }
        return Optional.ofNullable(response).map(OpenDotaPlayerResponse::profile) ;
    }
}
