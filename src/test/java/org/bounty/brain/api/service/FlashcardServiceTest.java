package org.bounty.brain.api.service;

import org.apache.commons.lang3.ObjectUtils;
import org.bounty.brain.api.constants.ApiErrorMessage;
import org.bounty.brain.api.dto.FlashcardRequest;
import org.bounty.brain.api.entity.Flashcard;
import org.bounty.brain.api.enums.DifficultyLevel;
import org.bounty.brain.api.exception.DataPersistenceException;
import org.bounty.brain.api.exception.EntityDeletionException;
import org.bounty.brain.api.exception.ResourceNotFoundException;
import org.bounty.brain.api.repository.FlashcardRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.ArgumentMatchers;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.jpa.domain.Specification;

import java.util.List;
import java.util.Optional;

import static org.bounty.brain.api.mock.Constants.*;
import static org.bounty.brain.api.mock.MockFactory.*;
import static org.bounty.brain.api.mock.MockFactory.buildFlashCard;
import static org.mockito.BDDMockito.*;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
public class FlashcardServiceTest {

    @InjectMocks
    private FlashcardService service;
    @Mock
    private FlashcardRepository repository;
    @Mock
    private DeckService deckService;

    @Test
    @DisplayName("Given a create flashcard request when trying to persist it should return success")
    public void create_returnSuccess() {
        // Given / Arrange
        FlashcardRequest request = buildFlashcardRequest();
        given(deckService.getById(anyLong())).willReturn(buildDeck());
        given(repository.save(any())).willReturn(buildFlashCard());

        //  When / Act
        Flashcard flashcard = service.create(DECK_ID, request);

        // Then / Assert
        assertTrue(ObjectUtils.isNotEmpty(flashcard));
        assertEquals(request.getQuestion(), flashcard.getQuestion());
        assertEquals(request.getAnswer(), flashcard.getAnswer());
        assertEquals(request.getCategory(), flashcard.getCategory());
        assertEquals(request.getDifficulty(), flashcard.getDifficulty());
    }

    @Test
    @DisplayName("Given a create flashcard request with non existent deck id when trying to persist it should throw a ResourceNotFoundException")
    public void create_throwResourceNotFoundException() {
        // Given / Arrange
        FlashcardRequest request = buildFlashcardRequest();
        given(deckService.getById(anyLong())).willThrow(ResourceNotFoundException.class);

        //  When / Act and // Then / Assert
        assertThrows(ResourceNotFoundException.class,
                () -> service.create(DECK_ID, request));
    }

    @Test
    @DisplayName("Given a create flashcard request when an unexpected error occur trying to persist it base should throw a DataPersistenceException")
    public void create_throwDataPersistenceException() {
        // Given / Arrange
        FlashcardRequest request = buildFlashcardRequest();
        given(deckService.getById(anyLong())).willReturn(buildDeck());
        given(repository.save(any())).willThrow(RuntimeException.class);

        //  When / Act and // Then / Assert
        DataPersistenceException exception = assertThrows(DataPersistenceException.class,
                () -> service.create(DECK_ID, request));
        assertEquals(ApiErrorMessage.FLASHCARD_PERSISTENCE_ERROR, exception.getMessage());
    }

    @Test
    @DisplayName("Given an update flashcard request when trying to update it should return success")
    public void update_returnSuccess() {
        // Given / Arrange
        Flashcard expected = buildFlashCard();
        FlashcardRequest request = buildFlashcardRequest();
        given(repository.findById(anyLong())).willReturn(Optional.of(expected));
        given(repository.save(any())).willReturn(expected);

        //  When / Act
        Flashcard actual = service.update(FLASHCARD_ID, request);

        // Then / Assert
        assertTrue(ObjectUtils.isNotEmpty(actual));
        assertEquals(expected.getQuestion(), actual.getQuestion());
        assertEquals(expected.getAnswer(), actual.getAnswer());
        assertEquals(expected.getCategory(), actual.getCategory());
        assertEquals(expected.getDifficulty(), actual.getDifficulty());
    }

    @Test
    @DisplayName("Given an update flashcard request with non existent id when trying to update it should throw a ResourceNotFoundException")
    public void update_throwResourceNotFoundException() {
        // Given / Arrange
        FlashcardRequest request = buildFlashcardRequest();
        given(repository.findById(anyLong())).willReturn(Optional.empty());

        //  When / Act and // Then / Assert
        ResourceNotFoundException exception = assertThrows(ResourceNotFoundException.class,
                () -> service.update(FLASHCARD_ID, request));
        assertEquals(ApiErrorMessage.FLASHCARD_NOT_FOUND, exception.getMessage());

    }

    @Test
    @DisplayName("Given an update flashcard request when an unexpected error occur trying to update it should return a DataPersistenceException")
    public void update_throwDataPersistenceException() {
        // Given / Arrange
        FlashcardRequest request = buildFlashcardRequest();
        given(repository.findById(anyLong())).willReturn(Optional.of(buildFlashCard()));
        given(repository.save(any())).willThrow(RuntimeException.class);

        //  When / Act and // Then / Assert
        DataPersistenceException exception = assertThrows(DataPersistenceException.class,
                () -> service.update(FLASHCARD_ID, request));
        assertEquals(ApiErrorMessage.FLASHCARD_PERSISTENCE_ERROR, exception.getMessage());
    }

    @Test
    @DisplayName("Given a valid flashcard id when trying to delete it should return success")
    public void delete_returnSuccess() {
        // Given / Arrange
        given(repository.findById(anyLong())).willReturn(Optional.of(buildFlashCard()));

        //  When / Act
        service.delete(FLASHCARD_ID);

        // Then / Assert
        verify(repository, times(1)).delete(any());
    }

    @Test
    @DisplayName("Given an invalid flashcard id when trying to delete it should throw a ResourceNotFoundException")
    public void delete_throwResourceNotFoundException() {
        // Given / Arrange
        given(repository.findById(anyLong())).willReturn(Optional.empty());

        //  When / Act and // Then / Assert
        ResourceNotFoundException exception = assertThrows(ResourceNotFoundException.class,
                () -> service.delete(FLASHCARD_ID));
        assertEquals(ApiErrorMessage.FLASHCARD_NOT_FOUND, exception.getMessage());
    }

    @Test
    @DisplayName("Given a valid flashcard id when an unexpected error occur trying to delete it should return a EntityDeletionException")
    public void delete_throwEntityDeletionException() {
        // Given / Arrange
        FlashcardRequest request = buildFlashcardRequest();
        given(repository.findById(anyLong())).willReturn(Optional.of(buildFlashCard()));
        willThrow(RuntimeException.class).given(repository).delete(any());

        //  When / Act and // Then / Assert
        EntityDeletionException exception = assertThrows(EntityDeletionException.class,
                () -> service.delete(FLASHCARD_ID));
        assertEquals(ApiErrorMessage.FLASHCARD_DELETION_ERROR, exception.getMessage());

    }

    @Test
    @DisplayName("Given a valid flashcard id when trying to retrieve it should return success")
    public void getById_returnSuccess() {
        // Given / Arrange
        Flashcard expected = buildFlashCard();
        given(repository.findById(anyLong())).willReturn(Optional.of(expected));

        //  When / Act
        Flashcard actual = service.getById(FLASHCARD_ID);

        // Then / Assert
        assertTrue(ObjectUtils.isNotEmpty(actual));
        assertEquals(expected.getQuestion(), actual.getQuestion());
        assertEquals(expected.getAnswer(), actual.getAnswer());
        assertEquals(expected.getCategory(), actual.getCategory());
        assertEquals(expected.getDifficulty(), actual.getDifficulty());
    }

    @Test
    @DisplayName("Given an invalid flashcard id when trying to retrieve it should throw a ResourceNotFoundException")
    public void getById_throwResourceNotFoundException() {
        // Given / Arrange
        given(repository.findById(anyLong())).willReturn(Optional.empty());

        //  When / Act and // Then / Assert
        ResourceNotFoundException exception = assertThrows(ResourceNotFoundException.class,
                () -> service.getById(FLASHCARD_ID));
        assertEquals(ApiErrorMessage.FLASHCARD_NOT_FOUND, exception.getMessage());
    }

    @Test
    @DisplayName("When trying to retrieve all flashcards should return success")
    public void getAll_returnSuccess() {
        // Given / Arrange
        List<Flashcard> expected = List.of(buildFlashCard());
        given(repository.findAll()).willReturn(expected);

        //  When / Act
        List<Flashcard> actual = service.getAll();

        // Then / Assert
        assertTrue(ObjectUtils.isNotEmpty(actual));
        assertEquals(expected.size(), actual.size());
    }

    @Test
    @DisplayName("When trying to retrieve all flashcards that matches the filter should return success")
    public void search_returnSuccess() {
        // Given / Arrange
        List<Flashcard> expected = List.of(buildFlashCard());
        given(repository.findAll(ArgumentMatchers.<Specification<Flashcard>>any())).willReturn(expected);

        //  When / Act
        List<Flashcard> actual = service.search(DECK_ID, DifficultyLevel.HARD, FLASHCARD_DEFAULT_CATEGORY);

        // Then / Assert
        assertTrue(ObjectUtils.isNotEmpty(actual));
        assertEquals(expected.size(), actual.size());
    }
}
