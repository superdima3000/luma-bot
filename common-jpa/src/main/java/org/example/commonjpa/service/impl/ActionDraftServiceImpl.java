package org.example.commonjpa.service.impl;

import lombok.RequiredArgsConstructor;
import org.example.commonjpa.entity.ActionDraft;
import org.example.commonjpa.entity.dto.ActionDraftCreateDto;
import org.example.commonjpa.mapper.ActionDraftMapper;
import org.example.commonjpa.repository.ActionDraftRepository;
import org.example.commonjpa.service.ActionDraftService;
import org.example.http.model.ActionModel;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ActionDraftServiceImpl implements ActionDraftService {

    private final ActionDraftRepository actionDraftRepository;
    private final ActionDraftMapper actionDraftMapper;

    @Override
    @Transactional
    public ActionDraft createActionDraft(ActionDraftCreateDto dto) {
        ActionDraft actionDraft = actionDraftMapper.toEntity(dto);
        return actionDraftRepository.save(actionDraft);
    }

    @Override
    @Transactional(readOnly = true)
    public ActionDraftCreateDto getActionDraft(Long sessionId) {
        ActionDraft actionDraft = actionDraftRepository.findBySessionId(sessionId);
        return actionDraftMapper.toDto(actionDraft);
    }

    @Override
    @Transactional
    public ActionDraft updateActionDraft(Long id, ActionDraftCreateDto dto) {
        ActionDraft existing = actionDraftRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("ActionDraft не найден с id: " + id));
        existing.setName(dto.getName());
        existing.setText(dto.getText());
        existing.setImage(dto.getImage());
        existing.setActionId(dto.getActionId());
        existing.setSessionId(dto.getSessionId());
        return actionDraftRepository.save(existing);
    }

    @Override
    @Transactional
    public void deleteActionDraft(Long sessionId) {
        ActionDraft actionDraft = actionDraftRepository.findBySessionId(sessionId);
        if (actionDraft != null) {
            actionDraftRepository.delete(actionDraft);
        }
    }

    @Override
    public ActionDraftCreateDto mapFromModel(ActionModel model) {
        return actionDraftMapper.toDraft(model);
    }
}
