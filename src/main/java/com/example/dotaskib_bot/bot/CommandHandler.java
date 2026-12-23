package com.example.dotaskib_bot.bot;

import org.springframework.stereotype.Service;

@Service
public class CommandHandler {
    public String handle(String text){
      return switch (text){
          case "/start" -> "Salam";
          case "/link" -> "linked";
          default -> "Ne ponyal";
      };
    }


}
