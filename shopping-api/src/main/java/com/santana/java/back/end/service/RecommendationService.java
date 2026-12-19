package com.santana.java.back.end.service;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Service;

import com.santana.java.back.end.dto.ItemDTO;
import com.santana.java.back.end.dto.RecommendationDTO;
import com.santana.java.back.end.dto.ShopDTO;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class RecommendationService {

    private final ChatClient.Builder chatClientBuilder;
    private final ShopService shopService;

    public String getRecommendations(String userIdentifier) {
        List<ShopDTO> shops = shopService
            .getByUser(userIdentifier);

        String purchaseHistory = shops.stream()
            .flatMap(shop -> shop.getItems().stream())
            .map(ItemDTO::getProductIdentifier)
            .distinct()
            .collect(Collectors.joining(", "));

        ChatClient chatClient = chatClientBuilder.build();

        return chatClient.prompt()
            .user(u -> u.text("""
                Com base no seguinte histórico de compras
                de um usuário, sugira 3 produtos que ele
                poderia gostar. Histórico de produtos
                comprados: {products}.
                Responda em português, de forma concisa,
                com o nome do produto e uma breve
                justificativa.
                """)
                .param("products", purchaseHistory))
            .call()
            .content();
    }

    public List<RecommendationDTO> getStructuredRecommendations(
            String userIdentifier) {

        List<ShopDTO> shops = shopService
            .getByUser(userIdentifier);

        String purchaseHistory = shops.stream()
            .flatMap(shop -> shop.getItems().stream())
            .map(ItemDTO::getProductIdentifier)
            .distinct()
            .collect(Collectors.joining(", "));

        ChatClient chatClient = chatClientBuilder.build();

        return chatClient.prompt()
            .user(u -> u.text("""
                Com base no seguinte histórico de compras
                de um usuário, sugira 3 produtos que ele
                poderia gostar. Histórico de produtos
                comprados: {products}.
                Para cada produto, forneça o nome e uma
                breve justificativa.
                """)
                .param("products", purchaseHistory))
            .call()
            .entity(new ParameterizedTypeReference<
                List<RecommendationDTO>>() {});
    }

}
