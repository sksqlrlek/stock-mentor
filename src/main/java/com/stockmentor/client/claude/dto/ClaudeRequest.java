package com.stockmentor.client.claude.dto;

import java.util.List;

import lombok.Getter;

@Getter
public class ClaudeRequest {

    private final String model;
    private final int max_tokens;
    private final List<Message> messages;

    public ClaudeRequest(String model, String userPrompt) {
        this.model = model;
        this.max_tokens = 2048;
        this.messages = List.of(new Message("user", userPrompt));
    }

    @Getter
    public static class Message {
        private final String role;
        private final String content;

        public Message(String role, String content) {
            this.role = role;
            this.content = content;
        }
    }
}