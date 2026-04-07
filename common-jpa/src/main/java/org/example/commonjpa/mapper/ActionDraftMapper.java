package org.example.commonjpa.mapper;

import org.example.commonjpa.entity.ActionDraft;
import org.example.commonjpa.entity.dto.ActionDraftCreateDto;
import org.example.http.model.ActionModel;
import org.springframework.stereotype.Component;

@Component
public class ActionDraftMapper {

    public ActionDraft toEntity(ActionDraftCreateDto dto) {
        if (dto == null) return null;

        return ActionDraft.builder()
                .id(dto.getId())
                .name(dto.getName())
                .text(dto.getText())
                .image(dto.getImage())
                .sessionId(dto.getSessionId())
                .actionId(dto.getActionId())
                .build();
    }

    public ActionDraftCreateDto toDto(ActionDraft entity) {
        if (entity == null) return null;

        return ActionDraftCreateDto.builder()
                .id(entity.getId())
                .name(entity.getName())
                .text(entity.getText())
                .image(entity.getImage())
                .sessionId(entity.getSessionId())
                .actionId(entity.getActionId())
                .build();
    }

    public ActionDraftCreateDto toDraft(ActionModel model) {
        if (model == null) return null;

        return ActionDraftCreateDto.builder()
                .name(model.getName())
                .text(model.getText())
                .image(model.getImage())
                .actionId(model.getId())
                .build();
    }
}
