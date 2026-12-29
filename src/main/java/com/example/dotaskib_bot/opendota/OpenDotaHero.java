package com.example.dotaskib_bot.opendota;

import com.fasterxml.jackson.annotation.JsonProperty;

public record OpenDotaHero(
        @JsonProperty("id") Integer id,
        @JsonProperty("localized_name") String name
) {}
