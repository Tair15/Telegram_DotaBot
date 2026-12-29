package com.example.dotaskib_bot.party;

public enum PartyChoice {
    GO("✅ Иду"),
    LATER("⏰ Через час"),
    NO("❌ Не могу");

    private final String label;

    PartyChoice(String label) {
        this.label = label;
    }

    public String label() {
        return label;
    }
}
