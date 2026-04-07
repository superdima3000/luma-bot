package com.example.myapp.controller;

import com.example.myapp.model.create.ActionCreateDto;
import com.example.myapp.model.dto.ActionDto;
import com.example.myapp.service.ActionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/actions")
@RequiredArgsConstructor
public class ActionController {

    private final ActionService actionService;

    @GetMapping
    public ResponseEntity<List<ActionDto>> getActions(
            @RequestParam(required = false) String actionName) {
        if (actionName == null) {
            return ResponseEntity.ok().body(actionService.getAllActions());
        }
        return ResponseEntity.ok().body(actionService.getActionsByName(actionName));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ActionDto> getAction(@PathVariable Long id) {
        return ResponseEntity.ok().body(actionService.getActionById(id));
    }

    @PostMapping
    public ResponseEntity<ActionDto> createAction(@RequestBody @Valid ActionCreateDto action) {
        var created = actionService.createAction(action);
        URI location = ServletUriComponentsBuilder
                .fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(created.getId())
                .toUri();
        return ResponseEntity.created(location).body(created);
    }

    @PutMapping("/{id}")
    public ResponseEntity<ActionDto> updateAction(
            @PathVariable Long id,
            @RequestBody @Valid ActionCreateDto action) {
        return ResponseEntity.ok().body(actionService.updateAction(id, action));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteAction(@PathVariable Long id) {
        actionService.deleteAction(id);
        return ResponseEntity.noContent().build();
    }
}
