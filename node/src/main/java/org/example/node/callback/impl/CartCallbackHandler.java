package org.example.node.callback.impl;

import com.fasterxml.jackson.core.JsonProcessingException;
import org.example.commonjpa.entity.dto.CartCreateDto;
import org.example.http.model.ItemModel;
import org.example.node.callback.AbstractCallbackHandler;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.meta.api.objects.CallbackQuery;

@Component
public class CartCallbackHandler extends AbstractCallbackHandler {
    @Override
    protected String getPrefix() {
        return "cart:";
    }

    @Override
    public void handle(CallbackQuery callbackQuery){
        Long chatId = callbackQuery.getMessage().getChatId();
        Integer messageId = callbackQuery.getMessage().getMessageId();
        Long userId = callbackQuery.getFrom().getId();

        String callbackData = callbackQuery.getData();
        var parts = callbackData.split(":");
        String destination = parts[1];

        switch (destination) {
            case "add" -> {
                Long productId = Long.parseLong(parts[2]);
                addToCart(chatId, messageId, userId, productId, true);
                answerCallbackQuery(callbackQuery.getId());
            }
            case "add_item" -> {
                String name = parts[2];
                String size = parts[3];
                String id = parts[4];
                productStatsService.incrementCartAdds(Long.parseLong(id), userId);
                addItemToCart(userId, name, size);

                senderService.deleteMessage(chatId, messageId);
                senderService.sendScheduledAnswer(chatId, "✅ Вещь добавлена в корзину!");
            }
            case "clear" -> {
                senderService.deleteMessage(chatId, messageId);
                clearCart(userId);
                menuService.showMainMenu(chatId, messageId, userUtil.isAdmin(userId));

            }
            case "remove" -> {
                senderService.deleteMessage(chatId, messageId);
                menuService.showCartList(chatId, messageId, userId);
            }
            case "remove_item" -> {
                Long cartId = Long.parseLong(parts[2]);
                removeFromCart(cartId);
                senderService.deleteMessage(chatId, messageId);
                menuService.showCart(chatId, messageId, userId);
            }
        }
    }

    private void removeFromCart(Long cartId) {
        cartService.delete(cartId);
    }

    private void clearCart(Long userId) {
        cartService.deleteByUserId(userId);
    }

    private void addItemToCart(Long userId, String name, String size) {
        var cartItem = CartCreateDto.builder()
                .productName(name)
                .size(size)
                .userId(userId)
                .build();

        cartService.create(cartItem);
    }

    private void addToCart(Long chatId, Integer messageId, Long userId, Long productId, Boolean toCart) {
        try {
            var product = clientService.getObject("http://localhost:8082/api/items/" + productId, ItemModel.class);
            var sizes = product.getSizes();
            var category = product.getCategory().getName();
            var name = product.getName();
            menuService.showAddToCartMenu(chatId, messageId, userId, name, sizeRendererUtil.render(sizes, category), productId, "cart");

        } catch (JsonProcessingException e) {
            throw new RuntimeException(e);
        }
    }
}
