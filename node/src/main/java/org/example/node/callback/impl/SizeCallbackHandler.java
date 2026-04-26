package org.example.node.callback.impl;

import com.fasterxml.jackson.core.JsonProcessingException;
import lombok.extern.slf4j.Slf4j;
import org.example.http.model.ItemModel;
import org.example.node.callback.AbstractCallbackHandler;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.meta.api.objects.CallbackQuery;

import java.util.List;

@Component
@Slf4j
public class SizeCallbackHandler extends AbstractCallbackHandler {

    @Override
    protected String getPrefix() {
        return "size:";
    }

    @Override
    public void handle(CallbackQuery callbackQuery) {
        String data = callbackQuery.getData();

        String[] parts = data.split(":");
        String size = parts[1];
        Long chatId = callbackQuery.getMessage().getChatId();
        Long userId = callbackQuery.getFrom().getId();
        Integer messageId = callbackQuery.getMessage().getMessageId();

        getItemsBySize(chatId, messageId, size);
    }

    public void getItemsBySize(Long chatId, Integer messageId, String size) {
        try {
            var items = clientService.getList("http://localhost:8082/api/items?sizes=" + size, ItemModel.class);
            menuService.showItemsList(items, chatId, messageId, 0, "size", size);
            senderService.deleteMessage(chatId, messageId);
        } catch (JsonProcessingException e) {
            throw new RuntimeException(e);
        }

    }
}
