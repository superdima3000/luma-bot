package org.example.bot.util;

import lombok.RequiredArgsConstructor;
import org.example.bot.bot.UpdateController;
import org.springframework.scheduling.TaskScheduler;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.meta.api.methods.updatingmessages.DeleteMessage;
import org.telegram.telegrambots.meta.api.objects.Message;

import java.time.Instant;

@RequiredArgsConstructor
@Component
public class TaskSchedulerUtil {

    private final TaskScheduler taskScheduler;
    private final UpdateController updateController;

    public void deleteAfterDelay(Message message, long delayMillis) {
        DeleteMessage deleteMessage = new DeleteMessage();
        deleteMessage.setChatId(message.getChatId());
        deleteMessage.setMessageId(message.getMessageId());

        Instant deleteAt = Instant.now().plusMillis(delayMillis);
        taskScheduler.schedule(
                () -> updateController.setDelete(deleteMessage),
                deleteAt
        );
    }
}
