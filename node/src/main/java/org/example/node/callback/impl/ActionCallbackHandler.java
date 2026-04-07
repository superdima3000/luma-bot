package org.example.node.callback.impl;

import com.fasterxml.jackson.core.JsonProcessingException;
import org.example.http.model.ActionModel;
import org.example.node.callback.AbstractCallbackHandler;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.meta.api.objects.CallbackQuery;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.InlineKeyboardMarkup;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.buttons.InlineKeyboardButton;

import java.util.ArrayList;
import java.util.List;

import static org.example.commonjpa.entity.enums.State.*;

@Component
public class ActionCallbackHandler extends AbstractCallbackHandler {
    @Override
    protected String getPrefix() {
        return "action:";
    }

    @Override
    public void handle(CallbackQuery callbackQuery) {
        Long chatId = callbackQuery.getMessage().getChatId();
        Integer messageId = callbackQuery.getMessage().getMessageId();
        Long userId = callbackQuery.getFrom().getId();

        String callbackData = callbackQuery.getData();
        var parts = callbackData.split(":");
        String destination = parts[1];

        switch (destination) {
            case "action" -> {
                Long actionId = Long.parseLong(parts[2]);
                showAction(chatId, messageId, actionId);
                senderService.deleteMessage(chatId, messageId);
            }
            case "add" -> {
                adminService.addAction(chatId, messageId, userId);
                senderService.deleteMessage(chatId, messageId);
            }
            case "remove" -> {
                menuService.showActionsListForDeletion(chatId, messageId);
                senderService.deleteMessage(chatId, messageId);
            }
            case "edit" -> {
                menuService.showActionsListForEditing(chatId, messageId);
                senderService.deleteMessage(chatId, messageId);
            }
            case "no_image" -> {
                adminService.finalizeAddAction(chatId, userId, messageId);
                answerCallbackQuery(callbackQuery.getId());
            }
            case "edit_action" -> {
                Long actionId = Long.parseLong(parts[2]);
                adminService.editAction(chatId, messageId, userId, actionId);
                senderService.deleteMessage(chatId, messageId);
            }
            case "edit_name" -> {
                Long actionId = Long.parseLong(parts[2]);
                senderService.deleteMessage(chatId, messageId);
                senderService.sendAnswer(chatId,"Введите название акции: ");
                userService.changeState(userId, WAITING_FOR_ACTION_NAME_EDIT);
            }
            case "edit_text" -> {
                Long actionId = Long.parseLong(parts[2]);
                senderService.deleteMessage(chatId, messageId);
                senderService.sendAnswer(chatId,"Введите описание акции: ");
                userService.changeState(userId, WAITING_FOR_ACTION_TEXT_EDIT);
            }
            case "edit_image" -> {
                Long actionId = Long.parseLong(parts[2]);
                senderService.deleteMessage(chatId, messageId);
                senderService.sendAnswer(chatId,"Отправьте изображение акции: ");
                userService.changeState(userId, WAITING_FOR_ACTION_IMAGE_EDIT);
            }
            case "edit_save" -> {
                Long actionId = Long.parseLong(parts[2]);
                senderService.deleteMessage(chatId, messageId);
                adminService.finalizeEditAction(chatId, messageId, userId);
            }
            case "delete" -> {
                Long actionId = Long.parseLong(parts[2]);
                adminService.removeAction(chatId, messageId, actionId);
                senderService.deleteMessage(chatId, messageId);
            }
            case "confirm" -> {
                Long actionId = Long.parseLong(parts[2]);
                adminService.removeActionProceed(chatId, messageId, actionId);
                senderService.deleteMessage(chatId, messageId);
            }

        }


    }

    private void showAction(Long chatId, Integer messageId, Long actionId) {
        try {
            var action = clientService.getObject("http://localhost:8082/api/actions/" + actionId, ActionModel.class);
            String text = action.getText();
            String name = action.getName();

            StringBuilder message = new StringBuilder();
            message.append(name).append("\n").append(text);
            var keyboard = createActionKeyboard();
            if (action.getImage() != null) {
                senderService.sendAnswerWithPhoto(chatId, message.toString(), keyboard, action.getImage());
            } else {
                senderService.sendAnswerWithKeyboard(chatId, message.toString(), keyboard);
            }

        } catch (JsonProcessingException e) {
            throw new RuntimeException(e);
        }

    }

    private InlineKeyboardMarkup createActionKeyboard() {
        var keyboard = new InlineKeyboardMarkup();
        List<List<InlineKeyboardButton>> rows = new ArrayList<>();
        var button = new InlineKeyboardButton();
        button.setText("◀️ Назад");
        button.setCallbackData("main_menu:actions");
        rows.add(List.of(button));
        keyboard.setKeyboard(rows);
        return keyboard;
    }
}
