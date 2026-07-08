package com.automarket.inventory.ai;

import com.automarket.ai.prompt.VehiclePromptBuilder;
import com.automarket.vehicle.Vehicle;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.ollama.OllamaChatModel;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;

@Service
public class AiService {

    private static final Logger logger = LoggerFactory.getLogger(AiService.class);

    private final ChatClient chatClient;
    private final VehiclePromptBuilder promptBuilder;

    public AiService(OllamaChatModel chatModel, VehiclePromptBuilder promptBuilder) {
        this.promptBuilder = promptBuilder;
        this.chatClient = ChatClient.builder(chatModel).build();
        logger.info("AiService initialized");
    }

    public String generateDescription(Vehicle vehicle) {
        String prompt = promptBuilder.buildPrompt(vehicle);
        return chatClient.prompt().user(prompt).call().content();
    }

    public Flux<String> streamDescription(Vehicle vehicle) {
        String prompt = promptBuilder.buildPrompt(vehicle);
        return chatClient.prompt().user(prompt).stream().content();
    }
}
