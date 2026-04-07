package org.example.commonjpa.service;

import org.example.commonjpa.entity.ActionDraft;
import org.example.commonjpa.entity.dto.ActionDraftCreateDto;
import org.example.http.model.ActionModel;

public interface ActionDraftService {

    ActionDraft createActionDraft(ActionDraftCreateDto dto);

    ActionDraftCreateDto getActionDraft(Long sessionId);

    ActionDraft updateActionDraft(Long id, ActionDraftCreateDto dto);

    void deleteActionDraft(Long sessionId);

    ActionDraftCreateDto mapFromModel(ActionModel model);
}
