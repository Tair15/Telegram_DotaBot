package com.example.dotaskib_bot.hero;

import com.example.dotaskib_bot.opendota.OpenDotaClient;
import com.example.dotaskib_bot.opendota.OpenDotaHero;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class HeroService {

    private final OpenDotaClient openDotaClient;
    private volatile Map<Integer, String> names = Map.of();

    /** Список грузится при первом обращении; если OpenDota недоступна, вернётся номер героя. */
    public String name(int heroId) {
        if (names.isEmpty()) {
            load();
        }
        return names.getOrDefault(heroId, "герой #" + heroId);
    }

    private synchronized void load() {
        if (!names.isEmpty()) {
            return;
        }
        try {
            names = openDotaClient.findHeroes().stream()
                    .collect(Collectors.toUnmodifiableMap(OpenDotaHero::id, OpenDotaHero::name));
        } catch (Exception e) {
            log.error("Не удалось загрузить список героев", e);
        }
    }
}
