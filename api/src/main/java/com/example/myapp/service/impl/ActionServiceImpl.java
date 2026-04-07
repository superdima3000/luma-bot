package com.example.myapp.service.impl;

import com.example.myapp.exception.ConflictException;
import com.example.myapp.exception.NotFoundException;
import com.example.myapp.mapper.ActionMapper;
import com.example.myapp.model.Action;
import com.example.myapp.model.create.ActionCreateDto;
import com.example.myapp.model.dto.ActionDto;
import com.example.myapp.repository.ActionRepository;
import com.example.myapp.service.ActionService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ActionServiceImpl implements ActionService {

    private final ActionRepository actionRepository;
    private final ActionMapper actionMapper;

    @Override
    @Transactional(readOnly = true)
    public List<ActionDto> getAllActions() {
        return actionRepository.findAll().stream()
                .map(actionMapper::toDto)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public ActionDto getActionById(Long id) {
        Action action = findActionByIdOrThrow(id);
        return actionMapper.toDto(action);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ActionDto> getActionsByName(String name) {
        var actions = actionRepository.findByNameContainingIgnoreCase(name);
        if (actions.isEmpty()) {
            throw new NotFoundException("Action not found");
        }
        return actions.stream().map(actionMapper::toDto).toList();
    }

    @Override
    @Transactional
    public ActionDto createAction(ActionCreateDto actionDto) {
        validateActionNameNotExists(actionDto.getName());
        Action action = actionMapper.toEntity(actionDto);
        action = actionRepository.save(action);
        return actionMapper.toDto(action);
    }

    @Override
    @Transactional
    public ActionDto updateAction(Long id, ActionCreateDto actionCreateDto) {
        Action existingAction = findActionByIdOrThrow(id);
        if (isNameChangedAndExists(existingAction, actionCreateDto.getName())) {
            throw new ConflictException(
                    "Action with name '" + actionCreateDto.getName() + "' already exists");
        }
        updateActionFields(existingAction, actionCreateDto);
        Action updatedAction = actionRepository.save(existingAction);
        return actionMapper.toDto(updatedAction);
    }

    @Override
    @Transactional
    public void deleteAction(Long id) {
        Action existingAction = findActionByIdOrThrow(id);
        actionRepository.delete(existingAction);
    }

    // --- private helpers ---

    private Action findActionByIdOrThrow(Long id) {
        return actionRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Action with id " + id + " not found"));
    }

    private void validateActionNameNotExists(String name) {
        if (actionRepository.existsByName(name)) {
            throw new ConflictException("Name " + name + " already exists");
        }
    }

    private boolean isNameChangedAndExists(Action existingAction, String newName) {
        return !existingAction.getName().equals(newName) &&
               actionRepository.existsByName(newName);
    }

    private void updateActionFields(Action action, ActionCreateDto dto) {
        if (dto.getName() != null) {
            action.setName(dto.getName());
        }
        if (dto.getImage() != null) {
            action.setImage(dto.getImage());
        }
        if (dto.getText() != null) {
            action.setText(dto.getText());
        }
    }
}
