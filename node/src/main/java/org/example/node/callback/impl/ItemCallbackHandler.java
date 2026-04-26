package org.example.node.callback.impl;

import com.fasterxml.jackson.core.JsonProcessingException;
import lombok.extern.slf4j.Slf4j;
import org.example.http.model.ImageModel;
import org.example.http.model.ItemModel;
import org.example.node.callback.AbstractCallbackHandler;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.meta.api.objects.CallbackQuery;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.InlineKeyboardMarkup;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.buttons.InlineKeyboardButton;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Component
@Slf4j
public class ItemCallbackHandler extends AbstractCallbackHandler {

    @Override
    protected String getPrefix() {
        return "item:";
    }

    @Override
    public void handle(CallbackQuery callbackQuery) {
        String data = callbackQuery.getData();

        String[] parts = data.split(":");
        Long itemId = Long.parseLong(parts[1]);
        String sourceType = parts[2];
        String sourceId = parts[3];
        Long chatId = callbackQuery.getMessage().getChatId();
        Long userId = callbackQuery.getFrom().getId();
        Integer messageId = callbackQuery.getMessage().getMessageId();

        try {
            var item = clientService.getObject("http://localhost:8082/api/items/" + itemId, ItemModel.class);
            log.debug("http://localhost:8082/api/items/" + itemId);
            List<ImageModel> images = clientService.getList("http://localhost:8082/api/items/" + itemId + "/images", ImageModel.class);
            log.debug("http://localhost:8082/api/items/" + itemId + "/images");
            String itemInfo = formatItemInfo(item);

            senderService.sendDeleteMediaGroup(chatId);
            addItemClick(itemId, userId);

            var keyboard = createItemKeyboard(sourceType, sourceId, itemId, item.getName());

            if (images.isEmpty()) {
                editMessageTextAndKeyboard(chatId, messageId, itemInfo, keyboard);
            } else {
                log.debug("Adding image to keyboard");
                editMessageTextMediaAndKeyboard(chatId, messageId, keyboard, itemInfo, images, itemId);
            }
            answerCallbackQuery(callbackQuery.getId());
        } catch (JsonProcessingException e) {
            throw new RuntimeException(e);
        }

    }

    private void addItemClick(Long itemId, Long userId) {
        productStatsService.incrementClick(itemId, userId);
    }

    private String formatItemInfo(ItemModel item) {
        StringBuilder info = new StringBuilder();
        info.append("<b>").append(item.getName()).append("</b>\n\n");

        if (item.getDescription() != null) {
            info.append(item.getDescription()).append("\n\n");
        }

        if (item.getPrice() != null) {
            info.append("💰 Цена: ").append(item.getPrice()).append(" руб.\n");
        }

        if (item.getCategory().getName().equals("Штаны")){
            info.append("\uD83D\uDD20 Размеры: ").append(sizeRendererUtil.renderSizeForPants(item.getSizes())).append("\n");
        } else {
            info.append("\uD83D\uDD20 Размеры: ").append(sizeRendererUtil.renderSize(item.getSizes())).append("\n");
        }


        return info.toString();
    }


    private InlineKeyboardMarkup createItemKeyboard(String sourceType, String sourceId, Long itemId, String itemName) {
        InlineKeyboardMarkup inlineKeyboardMarkup = new InlineKeyboardMarkup();
        List<List<InlineKeyboardButton>> rows = new ArrayList<>();

        InlineKeyboardButton contactBtn = new InlineKeyboardButton();
        contactBtn.setText("\uD83D\uDCDE Узнать больше");
        log.debug(textParserUtil.linkToAdmin(itemName));
        contactBtn.setUrl(textParserUtil.linkToAdmin(itemName));

        InlineKeyboardButton addToCartBtn = new InlineKeyboardButton();
        addToCartBtn.setText("\uD83D\uDED2 Добавить в корзину");
        addToCartBtn.setCallbackData("cart:add:" + itemId);

        InlineKeyboardButton backBtn = new InlineKeyboardButton();
        backBtn.setText("◀️ Назад");
        backBtn.setCallbackData("back:items:" + itemId + ":" + sourceType + ":" + sourceId);

        InlineKeyboardButton mainMenu = new InlineKeyboardButton();
        mainMenu.setText("\uD83C\uDFE0 Главное меню");
        mainMenu.setCallbackData("main_menu:main_menu:"+itemId);

        rows.add(List.of(contactBtn));
        rows.add(List.of(addToCartBtn));
        rows.add(List.of(backBtn));
        rows.add(List.of(mainMenu));
        inlineKeyboardMarkup.setKeyboard(rows);
        return inlineKeyboardMarkup;
    }
}
