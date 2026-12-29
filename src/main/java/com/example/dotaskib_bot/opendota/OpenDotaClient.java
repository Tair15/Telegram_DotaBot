package com.example.dotaskib_bot.opendota;


import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;

import java.util.List;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class OpenDotaClient {
    private static final Object[] MATCH_FIELDS = {
            "hero_id", "start_time", "duration", "game_mode", "lobby_type", "kills", "deaths", "assists",
            "gold_per_min", "xp_per_min", "hero_damage", "tower_damage", "last_hits", "lane", "party_size"};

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

    public List<OpenDotaHero> findHeroes() {
        OpenDotaHero[] response = openDotaRestClient.get().uri("/heroes").retrieve().body(OpenDotaHero[].class);
        return response == null ? List.of() : List.of(response);
    }

    /** Все матчи за последние дни; в отличие от recentMatches не ограничен 20 играми. */
    public List<OpenDotaRecentMatch> findMatches(Long accountId, int days) {
        OpenDotaRecentMatch[] response = openDotaRestClient.get()
                .uri(uri -> uri.path("/players/{id}/matches")
                        .queryParam("date", days)
                        .queryParam("significant", 0) // иначе не отдаёт турбо
                        .queryParam("project", MATCH_FIELDS)
                        .build(accountId))
                .retrieve().body(OpenDotaRecentMatch[].class);
        return response == null ? List.of() : List.of(response);
    }

    public List<OpenDotaRecentMatch> findRecentMatches(Long accountId) {
        OpenDotaRecentMatch[] response;

        try {
            response = openDotaRestClient.get().uri("/players/{id}/recentMatches", accountId).retrieve().body(OpenDotaRecentMatch[].class);
        } catch (HttpClientErrorException.NotFound e) {
            return List.of();
        }
        if (response == null) {
            return List.of();
        }
        return List.of(response);    }
}
