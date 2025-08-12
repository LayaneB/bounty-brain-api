package org.bounty.brain.api.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.bounty.brain.api.dto.DeckRequest;
import org.bounty.brain.api.dto.FlashcardRequest;
import org.bounty.brain.api.enums.DifficultyLevel;
import org.bounty.brain.api.entity.Deck;
import org.bounty.brain.api.entity.Flashcard;
import org.bounty.brain.api.service.DeckService;
import org.bounty.brain.api.service.FlashcardService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/deck")
@RequiredArgsConstructor
public class DeckController {

    private final DeckService deckService;
    private final FlashcardService flashcardService;

    @PostMapping
    public ResponseEntity<Deck> createDeck(@RequestBody @Valid DeckRequest request) {
        return ResponseEntity.ok(deckService.create(request));
    }

    @PutMapping("/{id}")
    public ResponseEntity<Deck> update(@PathVariable Long id, @RequestBody @Valid DeckRequest request) {
        return ResponseEntity.ok(deckService.update(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        deckService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Deck> getById(@PathVariable Long id) {
        return ResponseEntity.ok(deckService.getById(id));
    }

    @GetMapping
    public ResponseEntity<List<Deck>> getAll() {
        return ResponseEntity.ok(deckService.getAll());
    }

    @PostMapping("/{deckId}/flashcard")
    public ResponseEntity<Flashcard> addFlashcard(@PathVariable("deckId") Long deckId, @RequestBody @Valid FlashcardRequest request) {
        return ResponseEntity.ok(flashcardService.create(deckId, request));
    }

    @GetMapping("/{deckId}/flashcard")
    public ResponseEntity<List<Flashcard>> getDeckFlashcards(@PathVariable("deckId") Long deckId,
                                                            @RequestParam(required = false) DifficultyLevel difficulty,
                                                            @RequestParam(required = false) String category) {
        return ResponseEntity.ok(flashcardService.search(deckId, difficulty , category));
    }
}
