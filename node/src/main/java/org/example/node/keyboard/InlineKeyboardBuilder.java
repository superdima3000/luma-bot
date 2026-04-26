package org.example.node.keyboard;

import org.springframework.stereotype.Component;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.InlineKeyboardMarkup;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.buttons.InlineKeyboardButton;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;

@Component
public class InlineKeyboardBuilder {

    public <T> InlineKeyboardMarkup buildListKeyboard(
            List<T> items,
            Function<T, String> textExtractor,
            Function<T, String> dataExtractor,
            int buttonsPerRow,
            String backData) {
        return buildListKeyboard(items, textExtractor, dataExtractor, buttonsPerRow, backData, true);
    }

    public <T> InlineKeyboardMarkup buildListKeyboard(
            List<T> items,
            Function<T, String> textExtractor,
            Function<T, String> dataExtractor,
            int buttonsPerRow,
            String backData,
            boolean homeButton) {

        var keyboardMarkup = new InlineKeyboardMarkup();
        List<List<InlineKeyboardButton>> keyboard = new ArrayList<>();
        List<InlineKeyboardButton> row = new ArrayList<>();

        for (int i = 0; i < items.size(); i++) {
            T item = items.get(i);

            var button = new InlineKeyboardButton();
            button.setText(textExtractor.apply(item));
            button.setCallbackData(dataExtractor.apply(item));

            row.add(button);
            if (row.size() == buttonsPerRow || i == items.size() - 1) {
                keyboard.add(new ArrayList<>(row));
                row.clear();
            }
        }

        if (backData != null) {
            keyboard.add(List.of(createBackButton(backData)));
        }
        if (homeButton) {
            keyboard.add(List.of(crateHomeButton()));
        }

        keyboardMarkup.setKeyboard(keyboard);
        return keyboardMarkup;
    }

    public <T> InlineKeyboardMarkup buildPaginatedListKeyboard(
            List<T> items,
            Function<T, String> textExtractor,
            Function<T, String> dataExtractor,
            int buttonsPerRow,
            int page,
            int pageSize,
            String pagePrefix,
            String backData,
            boolean homeButton,
            String source,
            String sourceId) {

        var keyboardMarkup = new InlineKeyboardMarkup();
        List<List<InlineKeyboardButton>> keyboard = new ArrayList<>();

        // 1. Вычисляем индексы для текущей страницы
        int totalItems = items.size();
        int totalPages = (int) Math.ceil((double) totalItems / pageSize);

        // Защита от выхода за пределы
        if (page < 0) page = 0;
        if (page >= totalPages && totalPages > 0) page = totalPages - 1;

        int startIndex = page * pageSize;
        int endIndex = Math.min(startIndex + pageSize, totalItems);

        // Берем только те элементы, которые нужны для текущей страницы
        List<T> pageItems = items.subList(startIndex, endIndex);

        // 2. Отрисовываем кнопки элементов
        List<InlineKeyboardButton> row = new ArrayList<>();
        for (int i = 0; i < pageItems.size(); i++) {
            T item = pageItems.get(i);

            var button = new InlineKeyboardButton();
            button.setText(textExtractor.apply(item));
            button.setCallbackData(dataExtractor.apply(item));

            row.add(button);
            if (row.size() == buttonsPerRow || i == pageItems.size() - 1) {
                keyboard.add(new ArrayList<>(row));
                row.clear();
            }
        }

        // 3. Создаем ряд с кнопками пагинации (если страниц больше одной)
        if (totalPages > 1) {
            List<InlineKeyboardButton> paginationRow = new ArrayList<>();

            // Кнопка "Назад"
            if (page > 0) {
                var prevButton = new InlineKeyboardButton();
                prevButton.setText("⬅️");
                prevButton.setCallbackData(pagePrefix + Math.max(page - 1, 0) + ":" + source + ":" + sourceId);
                paginationRow.add(prevButton);
            }

            // Индикатор текущей страницы (опционально, можно убрать)
            var counterButton = new InlineKeyboardButton();
            counterButton.setText(String.format("%d / %d", page + 1, totalPages));
            counterButton.setCallbackData("ignore"); // Телеграм требует callback_data у каждой кнопки
            paginationRow.add(counterButton);

            // Кнопка "Вперед"
            if (page < totalPages - 1) {
                var nextButton = new InlineKeyboardButton();
                nextButton.setText("➡️");
                nextButton.setCallbackData(pagePrefix + (page + 1) + ":" + source + ":" + sourceId);
                paginationRow.add(nextButton);
            }

            keyboard.add(paginationRow);
        }

        // 4. Добавляем системные кнопки
        if (backData != null) {
            keyboard.add(List.of(createBackButton(backData)));
        }
        if (homeButton) {
            keyboard.add(List.of(crateHomeButton())); // Имя метода оставлено как в вашем коде
        }

        keyboardMarkup.setKeyboard(keyboard);
        return keyboardMarkup;
    }




    private InlineKeyboardButton createBackButton(String backData) {
        InlineKeyboardButton button = new InlineKeyboardButton();
        button.setText("◀️ Назад");
        button.setCallbackData("back:" + backData);
        return button;
    }

    private InlineKeyboardButton crateHomeButton() {
        InlineKeyboardButton button = new InlineKeyboardButton();
        button.setText("\uD83C\uDFE0 Главное меню");
        button.setCallbackData("main_menu:main_menu");
        return button;
    }
}
