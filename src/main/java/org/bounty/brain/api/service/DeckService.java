package org.bounty.brain.api.service;

import lombok.RequiredArgsConstructor;
import org.bounty.brain.api.constants.ApiErrorMessage;
import org.bounty.brain.api.dto.DeckRequest;
import org.bounty.brain.api.entity.Deck;
import org.bounty.brain.api.exception.DataPersistenceException;
import org.bounty.brain.api.exception.EntityDeletionException;
import org.bounty.brain.api.exception.ResourceNotFoundException;
import org.bounty.brain.api.repository.DeckRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class DeckService {

    private final DeckRepository repository;

    public Deck create(DeckRequest request) {
        try {
            Deck deck = Deck.builder()
                    .name(request.getName())
                    .description(request.getDescription())
                    .build();

            repository.save(deck);

            return deck;
        } catch (Exception e) {
            throw new DataPersistenceException(ApiErrorMessage.DECK_PERSISTENCE_ERROR);
        }

    }

    public Deck update(Long id, DeckRequest request) {
        try {
            Deck deck = repository.findById(id).orElseThrow(() -> new ResourceNotFoundException(ApiErrorMessage.DECK_NOT_FOUND));

            deck.setName(request.getName());
            deck.setDescription(request.getDescription());

            repository.save(deck);

            return deck;
        } catch (ResourceNotFoundException re) {
            throw re;
        } catch (Exception e) {
            throw new DataPersistenceException(ApiErrorMessage.DECK_PERSISTENCE_ERROR);
        }
    }

    public void delete(Long id) {
        try {
            Deck flashCard = repository.findById(id).orElseThrow(() -> new ResourceNotFoundException(ApiErrorMessage.DECK_NOT_FOUND));

            repository.delete(flashCard);
        } catch (ResourceNotFoundException re) {
            throw re;
        } catch (Exception e) {
            throw new EntityDeletionException(ApiErrorMessage.DECK_DELETION_ERROR);
        }
    }

    public Deck getById(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(ApiErrorMessage.DECK_NOT_FOUND));
    }

    public List<Deck> getAll() {
        return repository.findAll();
    }
}
