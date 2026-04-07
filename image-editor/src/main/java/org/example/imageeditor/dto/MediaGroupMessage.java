package org.example.imageeditor.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.InlineKeyboardMarkup;

import java.util.List;

// в общем модуле (shared/common)
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class MediaGroupMessage {
    private Long chatId;
    private String messageId;      // для последующего удаления
    private List<MediaItem> items;
    InlineKeyboardMarkup keyboard;

    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class MediaItem {
        private byte[] imageData;  // сжатый PNG
        private String caption;    // itemName
    }
}

