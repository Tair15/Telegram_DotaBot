package com.example.dotaskib_bot.opendota;

import com.fasterxml.jackson.annotation.JsonProperty;

public record OpenDotaProfile(
    @JsonProperty("account_id") Long accountId,
    @JsonProperty("personaname") String username
    ){
}
