package org.example.node.callback.impl;

import org.example.node.callback.AbstractCallbackHandler;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.meta.api.objects.CallbackQuery;

@Component
public class PaginationCallbackHandler extends AbstractCallbackHandler {
    @Override
    protected String getPrefix() {
        return "page:";
    }

    @Override
    public void handle(CallbackQuery callbackQuery) {
        String data = callbackQuery.getData();

        String[] parts = data.split(":");
        Integer page = Integer.parseInt(parts[1]);
        String source = parts[2];
        String sourceId = parts[3];
        Long chatId = callbackQuery.getMessage().getChatId();
        Long userId = callbackQuery.getFrom().getId();
        Integer messageId = callbackQuery.getMessage().getMessageId();



        menuService.showItemsList(chatId, messageId, page, source, sourceId);
        senderService.sendDeleteMediaGroup(chatId);
        senderService.deleteMessage(chatId, messageId);
    }
}
