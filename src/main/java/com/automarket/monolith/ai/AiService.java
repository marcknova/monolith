package com.automarket.monolith.ai;

import com.automarket.monolith.ai.prompt.VehiclePromptBuilder;
import com.automarket.monolith.vehicle.Vehicle;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.ollama.OllamaChatModel;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Service
public class AiService {

    private static final Logger logger = LoggerFactory.getLogger(AiService.class);

    private final ChatClient chatClient;
    private final VehiclePromptBuilder promptBuilder;

    public AiService(OllamaChatModel chatModel, VehiclePromptBuilder promptBuilder) {
        this.promptBuilder = promptBuilder;
        this.chatClient = ChatClient.builder(chatModel).build();
        logger.info("✅ AiService inicializado con ChatModel");
    }

    public String generateDescription(Vehicle vehicle) {

        logger.info("📝 Generando descripción para: {} {}", vehicle.getMake(), vehicle.getModel());

        String prompt = promptBuilder.buildPrompt(vehicle);

        logger.info("📋 Prompt construido: {} caracteres", prompt.length());

        return chatClient.prompt().user(prompt).call().content();
    }

    public Flux<String> streamDescription(Vehicle vehicle) {

        logger.info("📡 Generando stream para: {} {}", vehicle.getMake(), vehicle.getModel());

        String prompt = promptBuilder.buildPrompt(vehicle);

        return chatClient.prompt().user(prompt).stream().content();
    }
}
