package com.example.myapp.service;

import com.example.myapp.model.create.ActionCreateDto;
import com.example.myapp.model.dto.ActionDto;

import java.util.List;

public interface ActionService {
    List<ActionDto> getAllActions();

    ActionDto getActionById(Long id);

    List<ActionDto> getActionsByName(String name);

    ActionDto createAction(ActionCreateDto actionDto);

    ActionDto updateAction(Long id, ActionCreateDto actionDto);

    void deleteAction(Long id);
}
