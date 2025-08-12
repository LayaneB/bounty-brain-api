package org.bounty.brain.api.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.bounty.brain.api.dto.FlashcardRequest;
import org.bounty.brain.api.entity.Flashcard;
import org.bounty.brain.api.service.FlashcardService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/flashcard")
@RequiredArgsConstructor
public class FlashCardController {

    private final FlashcardService service;

    @PostMapping("/deck/{deckId}")
    public ResponseEntity<Flashcard> create(@PathVariable Long deckId, @RequestBody @Valid FlashcardRequest request) {
        return ResponseEntity.ok(service.create(deckId, request));
    }

    @PutMapping("/{id}")
    public ResponseEntity<Flashcard> update(@PathVariable Long id, @RequestBody @Valid FlashcardRequest request) {
        return ResponseEntity.ok(service.update(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Flashcard> getById(@PathVariable Long id) {
        return ResponseEntity.ok(service.getById(id));
    }

    @GetMapping
    public ResponseEntity<?> getAll() {
        return ResponseEntity.ok(service.getAll());
    }
}
