package com.scaler.productcatalogserviceevening.services;

import com.scaler.productcatalogserviceevening.clients.GroqClient;
import com.scaler.productcatalogserviceevening.dtos.GroqChatResponseDto;
import com.scaler.productcatalogserviceevening.models.Product;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClientException;

import java.util.List;
import java.util.Map;

@Service
public class PitchService {
    private final static String MODEL = "openai/gpt-oss-20b";
    private final static String REASONING_EFFORT = "low";
    private final static Integer MAX_TOKEN = 300;
    private final static String SYSTEM_PROMPT = "You are a marketing copywriter for ShopNest, an online store. You write short push notifications that make people want to open the app.";


    private final GroqClient groqClient;

    public PitchService(GroqClient groqClient) {
        this.groqClient = groqClient;
    }

    public String generatePitch(Product product) {
        try{
            Map<String, Object>  body = Map.of(
                    "model",  MODEL,
                    "reasoning_effort", REASONING_EFFORT,
                    "max_completion_tokens" , MAX_TOKEN,
                    "messages", List.of(
                            Map.of("role", "system",
                                    "content", SYSTEM_PROMPT),
                            Map.of("role", "user",
                                    "content", userPromptFormatter(product)
                            )
                    )
            );

            GroqChatResponseDto response = groqClient.chat(body);

            if(response != null && response.getChoices() != null && !response.getChoices().isEmpty()
                    && response.getChoices().get(0).getMessage() != null) {
                return response.getChoices().get(0).getMessage().getContent();
            }
            return "dummy pitch";
        }catch (RestClientException e){
            System.out.println("Error while calling Groq API : " + e.getMessage());
            return "dummy pitch";
        }

    }

    private String userPromptFormatter(Product product) {
        return """
                Write ONE push notification for this product.
                Rules:
                -Maximum 25 words.
                - Mention the price.
                - At most one emoji.
                - No hashtags.
                - Reply with only the notification text.
                
                Product: %s
                Category: %s
                Price: %s
                Details: %s
                """.formatted(product.getName(), product.getCategory().getName(), product.getPrice(), product.getDescription());
    }
}
