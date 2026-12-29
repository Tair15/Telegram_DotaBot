package com.example.dotaskib_bot.bet;

/** Одно угадывание — одно очко. */
public record BetScore(String name, int points, int total) {}
