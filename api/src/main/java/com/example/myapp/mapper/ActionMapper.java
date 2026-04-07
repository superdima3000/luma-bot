package com.example.myapp.mapper;

import com.example.myapp.model.Action;
import com.example.myapp.model.create.ActionCreateDto;
import com.example.myapp.model.dto.ActionDto;
import org.springframework.stereotype.Component;

@Component
public class ActionMapper implements Mapper<Action, ActionDto, ActionCreateDto> {

    @Override
    public ActionDto toDto(Action f) {
        return ActionDto.builder()
                .id(f.getId())
                .name(f.getName())
                .image(f.getImage())
                .text(f.getText())
                .build();
    }

    @Override
    public Action toEntity(ActionCreateDto t) {
        return Action.builder()
                .image(t.getImage())
                .name(t.getName())
                .text(t.getText())
                .build();
    }
}
