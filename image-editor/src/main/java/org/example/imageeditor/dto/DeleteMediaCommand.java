package org.example.imageeditor.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class DeleteMediaCommand {
    private String chatId;
    private String mediaGroupId; // это твой message.getMessageId()
}