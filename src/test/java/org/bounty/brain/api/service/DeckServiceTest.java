package org.bounty.brain.api.service;

import org.apache.commons.lang3.ObjectUtils;
import org.bounty.brain.api.constants.ApiErrorMessage;
import org.bounty.brain.api.dto.DeckRequest;
import org.bounty.brain.api.entity.Deck;
import org.bounty.brain.api.exception.DataPersistenceException;
import org.bounty.brain.api.exception.EntityDeletionException;
import org.bounty.brain.api.exception.ResourceNotFoundException;
import org.bounty.brain.api.repository.DeckRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.bounty.brain.api.mock.Constants.*;
import static org.bounty.brain.api.mock.MockFactory.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.BDDMockito.*;

@ExtendWith(MockitoExtension.class)
public class DeckServiceTest {

    @InjectMocks
    private DeckService service;

    @Mock
    private DeckRepository repository;

    @Test
    @DisplayName("Given a create deck request when trying to persist it should return success")
    public void create_returnSuccess() {
        // Given / Arrange
        DeckRequest request = buildDeckRequest();
        Deck expected = buildDeck();
        given(repository.save(any())).willReturn(expected);

        //  When / Act
        Deck deck = service.create(request);

        // Then / Assert
        assertTrue(ObjectUtils.isNotEmpty(deck));
        assertEquals(expected.getName(), deck.getName());
        assertEquals(expected.getDescription(), deck.getDescription());
    }

    @Test
    @DisplayName("Given a create deck request when an unexpected error occur trying to persist it base should throw a DataPersistenceException")
    public void create_throwDataPersistenceException() {
        // Given / Arrange
        DeckRequest request = buildDeckRequest();
        given(repository.save(any())).willThrow(RuntimeException.class);

        //  When / Act and // Then / Assert
        DataPersistenceException exception = assertThrows(DataPersistenceException.class,
                () -> service.create(request));
        assertEquals(ApiErrorMessage.DECK_PERSISTENCE_ERROR, exception.getMessage());
    }

    @Test
    @DisplayName("Given an update deck request when trying to update it should return success")
    public void update_returnSuccess() {
        // Given / Arrange
        DeckRequest request = buildDeckRequest();
        Deck expected = buildDeck();
        given(repository.findById(anyLong())).willReturn(Optional.of(expected));
        given(repository.save(any())).willReturn(expected);

        //  When / Act
        Deck actual = service.update(DECK_ID, request);

        // Then / Assert
        assertTrue(ObjectUtils.isNotEmpty(actual));
        assertEquals(expected.getName(), actual.getName());
        assertEquals(expected.getDescription(), actual.getDescription());
    }

    @Test
    @DisplayName("Given an update deck request with non existent id when trying to update it should throw a ResourceNotFoundException")
    public void update_throwResourceNotFoundException() {
        // Given / Arrange
        DeckRequest request = buildDeckRequest();
        given(repository.findById(anyLong())).willReturn(Optional.empty());

        //  When / Act and // Then / Assert
        ResourceNotFoundException exception = assertThrows(ResourceNotFoundException.class,
                () -> service.update(DECK_ID, request));
        assertEquals(ApiErrorMessage.DECK_NOT_FOUND, exception.getMessage());

    }

    @Test
    @DisplayName("Given an update deck request when an unexpected error occur trying to update it should return a DataPersistenceException")
    public void update_throwDataPersistenceException() {
        // Given / Arrange
        DeckRequest request = buildDeckRequest();
        given(repository.findById(anyLong())).willReturn(Optional.of(buildDeck()));
        given(repository.save(any())).willThrow(RuntimeException.class);

        //  When / Act and // Then / Assert
        DataPersistenceException exception = assertThrows(DataPersistenceException.class,
                () -> service.update(DECK_ID, request));
        assertEquals(ApiErrorMessage.DECK_PERSISTENCE_ERROR, exception.getMessage());
    }

    @Test
    @DisplayName("Given a valid deck id when trying to delete it should return success")
    public void delete_returnSuccess() {
        // Given / Arrange
        given(repository.findById(anyLong())).willReturn(Optional.of(buildDeck()));

        //  When / Act
        service.delete(DECK_ID);

        // Then / Assert
        verify(repository, times(1)).delete(any());
    }

    @Test
    @DisplayName("Given an invalid deck id when trying to delete it should throw a ResourceNotFoundException")
    public void delete_throwResourceNotFoundException() {
        // Given / Arrange
        given(repository.findById(anyLong())).willReturn(Optional.empty());

        //  When / Act and // Then / Assert
        ResourceNotFoundException exception = assertThrows(ResourceNotFoundException.class,
                () -> service.delete(DECK_ID));
        assertEquals(ApiErrorMessage.DECK_NOT_FOUND, exception.getMessage());
    }

    @Test
    @DisplayName("Given a valid deck id when an unexpected error occur trying to delete it should return a EntityDeletionException")
    public void delete_throwEntityDeletionException() {
        // Given / Arrange
        given(repository.findById(anyLong())).willReturn(Optional.of(buildDeck()));
        willThrow(RuntimeException.class).given(repository).delete(any());

        //  When / Act and // Then / Assert
        EntityDeletionException exception = assertThrows(EntityDeletionException.class,
                () -> service.delete(DECK_ID));
        assertEquals(ApiErrorMessage.DECK_DELETION_ERROR, exception.getMessage());

    }

    @Test
    @DisplayName("Given a valid deck id when trying to retrieve it should return success")
    public void getById_returnSuccess() {
        // Given / Arrange
        Deck expected = buildDeck();
        given(repository.findById(anyLong())).willReturn(Optional.of(expected));

        //  When / Act
        Deck actual = service.getById(DECK_ID);

        // Then / Assert
        assertTrue(ObjectUtils.isNotEmpty(actual));
        assertEquals(expected.getName(), actual.getName());
        assertEquals(expected.getDescription(), actual.getDescription());
    }

    @Test
    @DisplayName("Given an invalid deck id when trying to retrieve it should throw a ResourceNotFoundException")
    public void getById_throwResourceNotFoundException() {
        // Given / Arrange
        given(repository.findById(anyLong())).willReturn(Optional.empty());

        //  When / Act and // Then / Assert
        ResourceNotFoundException exception = assertThrows(ResourceNotFoundException.class,
                () -> service.getById(DECK_ID));
        assertEquals(ApiErrorMessage.DECK_NOT_FOUND, exception.getMessage());
    }

    @Test
    @DisplayName("When trying to retrieve all decks should return success")
    public void getAll_returnSuccess() {
        // Given / Arrange
        List<Deck> expected = List.of(buildDeck());
        given(repository.findAll()).willReturn(expected);

        //  When / Act
        List<Deck> actual = service.getAll();

        // Then / Assert
        assertTrue(ObjectUtils.isNotEmpty(actual));
        assertEquals(expected.size(), actual.size());
    }
}
