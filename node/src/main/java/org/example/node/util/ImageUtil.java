package org.example.node.util;

import org.example.imageeditor.dto.ImageDto;
import org.example.imageeditor.dto.MediaGroupMessage;
import org.example.node.service.SenderService;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.InlineKeyboardMarkup;

import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Component
public class ImageUtil {
    private final SenderService senderService;

    public ImageUtil(SenderService senderService) {
        this.senderService = senderService;
    }

    public void bytesToMediaGroupMessages(Long chatId, List<ImageDto> imageDtos,
                                                             List<InputStream> streams,
                                                             InlineKeyboardMarkup keyboard) {
        List<MediaGroupMessage.MediaItem> items = new ArrayList<>();

        for (int i = 0; i < streams.size(); i++) {
            try {
                byte[] data = streams.get(i).readAllBytes();
                items.add(MediaGroupMessage.MediaItem.builder()
                        .imageData(data)
                        .caption(imageDtos.get(i).getItemName())
                        .build());
            } catch (IOException e) {
                // обработка
            }
        }

        MediaGroupMessage message = MediaGroupMessage.builder()
                .chatId(chatId)
                .messageId(UUID.randomUUID().toString())
                .keyboard(keyboard)// твой идентификатор группы
                .items(items)
                .build();
        senderService.sendMediaGroupForMenu(chatId, message);
    }
}
