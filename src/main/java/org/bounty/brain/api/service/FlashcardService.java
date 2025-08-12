package org.bounty.brain.api.service;

import lombok.RequiredArgsConstructor;
import org.bounty.brain.api.constants.ApiErrorMessage;
import org.bounty.brain.api.dto.FlashcardRequest;
import org.bounty.brain.api.enums.DifficultyLevel;
import org.bounty.brain.api.entity.Deck;
import org.bounty.brain.api.entity.Flashcard;
import org.bounty.brain.api.exception.DataPersistenceException;
import org.bounty.brain.api.exception.EntityDeletionException;
import org.bounty.brain.api.exception.ResourceNotFoundException;
import org.bounty.brain.api.repository.FlashcardRepository;
import org.bounty.brain.api.repository.specification.FlashcardSpec;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class FlashcardService {

    private final FlashcardRepository repository;
    private final DeckService deckService;

    private final Long id = 1L;

    public Flashcard create(Long deckId, FlashcardRequest request) {
        try {
            Deck deck = deckService.getById(deckId);
            Flashcard flashCard = Flashcard.builder()
                    .question(request.getQuestion())
                    .answer(request.getAnswer())
                    .difficulty(request.getDifficulty())
                    .category(request.getCategory())
                    .deck(deck)
                    .build();

            return repository.save(flashCard);
        } catch (ResourceNotFoundException re) {
            throw re;
        } catch (Exception e) {
            throw new DataPersistenceException(ApiErrorMessage.FLASHCARD_PERSISTENCE_ERROR);
        }

    }

    public Flashcard update(Long id, FlashcardRequest request) {
        try {
            Flashcard flashCard = repository.findById(id)
                    .orElseThrow(() -> new ResourceNotFoundException(ApiErrorMessage.FLASHCARD_NOT_FOUND));

            flashCard.setQuestion(request.getQuestion());
            flashCard.setAnswer(request.getAnswer());
            flashCard.setCategory(request.getCategory());
            flashCard.setDifficulty(request.getDifficulty());

            repository.save(flashCard);

            return flashCard;
        } catch (ResourceNotFoundException re) {
            throw re;
        } catch (Exception e) {
            throw new DataPersistenceException(ApiErrorMessage.FLASHCARD_PERSISTENCE_ERROR);
        }
    }

    public void delete(Long id) {
        try {
            Flashcard flashCard = repository.findById(id)
                    .orElseThrow(() -> new ResourceNotFoundException(ApiErrorMessage.FLASHCARD_NOT_FOUND));

            repository.delete(flashCard);
        } catch (ResourceNotFoundException re) {
            throw re;
        } catch (Exception e) {
            throw new EntityDeletionException(ApiErrorMessage.FLASHCARD_DELETION_ERROR);
        }
    }

    public Flashcard getById(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(ApiErrorMessage.FLASHCARD_NOT_FOUND));

    }

    public List<Flashcard> getAll() {
        return repository.findAll();
    }

    public List<Flashcard> search(Long deckId, DifficultyLevel difficulty, String category) {
        Specification<Flashcard> spec = FlashcardSpec.withFilters(deckId, difficulty, category);
        return repository.findAll(spec);
    }
}
