package com.santana.java.back.end.service;

import com.santana.java.back.end.dto.ItemDTO;
import com.santana.java.back.end.dto.ShopDTO;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.ai.chat.client.ChatClient;

import java.util.List;

@ExtendWith(MockitoExtension.class)
public class RecommendationServiceTest {

    @InjectMocks
    private RecommendationService recommendationService;

    @Mock
    private ChatClient.Builder chatClientBuilder;

    @Mock
    private ChatClient chatClient;

    @Mock
    private ShopService shopService;

    @Test
    void testGetRecommendations() {
        ShopDTO shop = new ShopDTO();
        shop.setUserIdentifier("123");
        shop.setItems(List.of(
            new ItemDTO("tv", 1000F)));

        Mockito.when(shopService.getByUser("123"))
            .thenReturn(List.of(shop));
        Mockito.when(chatClientBuilder.build())
            .thenReturn(chatClient);

        // Mock da cadeia de chamadas do ChatClient
        // ... configurar os mocks conforme necessário

        // Verificar que o serviço chama o shopService
        Mockito.verify(shopService, Mockito.times(1))
            .getByUser("123");
    }
}
