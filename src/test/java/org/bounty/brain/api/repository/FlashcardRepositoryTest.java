package org.bounty.brain.api.repository;

import org.bounty.brain.api.enums.DifficultyLevel;
import org.bounty.brain.api.entity.Deck;
import org.bounty.brain.api.entity.Flashcard;

import org.bounty.brain.api.integrationtests.testcontainers.AbstractIntegrationTest;
import org.bounty.brain.api.repository.specification.FlashcardSpec;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.data.jpa.domain.Specification;

import java.util.List;
import java.util.Optional;

import static org.bounty.brain.api.mock.Constants.*;
import static org.bounty.brain.api.mock.MockFactory.*;
import static org.junit.jupiter.api.Assertions.*;


@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
public class FlashcardRepositoryTest extends AbstractIntegrationTest {

    @Autowired
    private FlashcardRepository repository;
    @Autowired
    private TestEntityManager manager;

    Flashcard flashcard;
    Deck deck;

    @BeforeEach
    public void setUp() {
        // Given / Arrange
        flashcard = buildFlashCard();
        deck = manager.persist(buildDeck());
        flashcard.setDeck(deck);
    }

    @Test
    @DisplayName("Given that there is a flashcard saved on data base when trying to retrieve it by id should return the flashcard entity")
    public void findById_returnSuccess() {
        // Given / Arrange
        repository.save(flashcard);

        // When / Act
        Optional<Flashcard> flashcardOpt  = repository.findById(flashcard.getId());

        // Then / Assert
        assertTrue(flashcardOpt.isPresent());
        assertEquals(flashcard.getQuestion(), flashcardOpt.get().getQuestion());
        assertEquals(flashcard.getAnswer(), flashcardOpt.get().getAnswer());
        assertEquals(flashcard.getDifficulty(), flashcardOpt.get().getDifficulty());
        assertEquals(flashcard.getCategory(), flashcardOpt.get().getCategory());
    }

    @Test
    @DisplayName("Given a non-existent id when trying to retrieve a flashcard by id should return an empty Optional")
    public void findById_nonExistentId_returnEmpty() {
        // Given / Arrange
        Long noExistentId = 100L;

        // When / Act

        Optional<Flashcard> flashcardOpt = repository.findById(noExistentId);

        // Then / Assert
        assertTrue(flashcardOpt.isEmpty());
    }

    @Test
    @DisplayName("Given a valid flashcard object when trying to save it should create it on data base")
    public void save_returnSuccess() {

        // When / Act

        Flashcard flashcardDB = repository.save(flashcard);

        // Then / Assert
        assertNotNull(flashcardDB);
        assertEquals(flashcard.getQuestion(), flashcardDB.getQuestion());
        assertEquals(flashcard.getAnswer(), flashcardDB.getAnswer());
        assertEquals(flashcard.getDifficulty(), flashcardDB.getDifficulty());
        assertEquals(flashcard.getCategory(), flashcardDB.getCategory());
    }

    @Test
    @DisplayName("Given a flashcard with null question when trying to save it should throw an exception")
    public void save_questionIsNull_throwsException() {
        // Given / Arrange
        flashcard.setQuestion(null);

        //  When / Act and Then / Assert
        assertThrows(Exception.class, () -> repository.save(flashcard));
    }

    @Test
    @DisplayName("Given a flashcard with null answer when trying to save it should throw an exception")
    public void save_answerIsNull_throwsException() {
        // Given / Arrange
        flashcard.setAnswer(null);

        //  When / Act and Then / Assert
        assertThrows(Exception.class, () -> repository.save(flashcard));
    }

    @Test
    @DisplayName("Given a specification with a valid category when calling findAll should return a list of flashcards")
    public void findAll_categoryFilter_returnSuccess() {
        // Given / Arrange
        Flashcard flashcardDiffCategory = buildFlashCard();
        flashcardDiffCategory.setCategory(FLASHCARD_WANO_CATEGORY);
        flashcardDiffCategory.setDeck(deck);
        repository.saveAll(List.of(flashcard, flashcardDiffCategory));
        Specification<Flashcard> spec = FlashcardSpec.withFilters(flashcard.getDeck().getId(), null, flashcard.getCategory());

        //  When / Act
        List<Flashcard> flashcards = repository.findAll(spec);

        // Then / Assert
        assertFalse(flashcards.isEmpty());
        assertEquals(1, flashcards.size());
        assertEquals(flashcard.getQuestion(), flashcards.get(0).getQuestion());
        assertEquals(flashcard.getAnswer(), flashcards.get(0).getAnswer());
        assertEquals(flashcard.getCategory(), flashcards.get(0).getCategory());
        assertEquals(flashcard.getDifficulty(), flashcards.get(0).getDifficulty());

    }

    @Test
    @DisplayName("Given a specification with a non-existent category when calling findAll should return an empty list")
    public void findAll_invalidCategoryFilter_returnEmpty() {
        // Given / Arrange
        repository.save(flashcard);
        Specification<Flashcard> spec = FlashcardSpec.withFilters(flashcard.getDeck().getId(), null, FLASHCARD_WANO_CATEGORY);

        //  When / Act
        List<Flashcard> flashcards = repository.findAll(spec);

        // Then / Assert
        assertTrue(flashcards.isEmpty());

    }

    @Test
    @DisplayName("Given a specification with a valid difficulty when calling findAll should return a list of flashcards")
    public void findAll_difficultyFilter_returnSuccess() {
        // Given / Arrange
        Flashcard flashcardExpert = buildFlashCard();
        flashcardExpert.setDifficulty(DifficultyLevel.EXPERT);
        flashcardExpert.setDeck(deck);
        repository.saveAll(List.of(flashcard, flashcardExpert));
        Specification<Flashcard> spec = FlashcardSpec.withFilters(flashcard.getDeck().getId(), flashcard.getDifficulty(), null);

        //  When / Act
        List<Flashcard> flashcards = repository.findAll(spec);

        // Then / Assert
        assertFalse(flashcards.isEmpty());
        assertEquals(1, flashcards.size());
        assertEquals(flashcard.getQuestion(), flashcards.get(0).getQuestion());
        assertEquals(flashcard.getAnswer(), flashcards.get(0).getAnswer());
        assertEquals(flashcard.getCategory(), flashcards.get(0).getCategory());
        assertEquals(flashcard.getDifficulty(), flashcards.get(0).getDifficulty());

    }

    @Test
    @DisplayName("Given a specification with a non-existent difficulty level when calling findAll should return an empty list")
    public void findAll_invalidDifficultyFilter_returnEmpty() {
        // Given / Arrange
        repository.save(flashcard);
        Specification<Flashcard> spec = FlashcardSpec.withFilters(flashcard.getDeck().getId(), DifficultyLevel.EXPERT, null);

        //  When / Act
        List<Flashcard> flashcards = repository.findAll(spec);

        // Then / Assert
        assertTrue(flashcards.isEmpty());

    }

    @Test
    @DisplayName("Given a specification with a valid difficulty when calling findAll should return a list of flashcards")
    public void findAll_deckId_returnSuccess() {
        // Given / Arrange
        repository.save(flashcard);
        Specification<Flashcard> spec = FlashcardSpec.withFilters(flashcard.getDeck().getId(), null, null);

        //  When / Act
        List<Flashcard> flashcards = repository.findAll(spec);

        // Then / Assert
        assertFalse(flashcards.isEmpty());
        assertEquals(1, flashcards.size());
        assertEquals(flashcard.getQuestion(), flashcards.get(0).getQuestion());
        assertEquals(flashcard.getAnswer(), flashcards.get(0).getAnswer());
        assertEquals(flashcard.getCategory(), flashcards.get(0).getCategory());
        assertEquals(flashcard.getDifficulty(), flashcards.get(0).getDifficulty());

    }

    @Test
    @DisplayName("Given a specification with a non-existent deck id when calling findAll should return an empty list")
    public void findAll_invalidDeckId_returnEmpty() {
        // Given / Arrange
        repository.save(flashcard);
        Specification<Flashcard> spec = FlashcardSpec.withFilters(DECK_INVALID_ID, null, null);

        //  When / Act
        List<Flashcard> flashcards = repository.findAll(spec);

        // Then / Assert
        assertTrue(flashcards.isEmpty());

    }

    @Test
    @DisplayName("Given a specification with a non-existent deck id when calling findAll should return an empty list")
    public void findAll_allFilters_returnSuccess() {
        // Given / Arrange
        Flashcard flashcardHard = buildFlashCard();
        flashcardHard.setDifficulty(DifficultyLevel.HARD);
        flashcardHard.setDeck(deck);
        repository.saveAll(List.of(flashcardHard, flashcard));
        Specification<Flashcard> spec = FlashcardSpec
                .withFilters(flashcard.getDeck().getId(), flashcard.getDifficulty(), flashcard.getCategory());

        //  When / Act
        List<Flashcard> flashcards = repository.findAll(spec);

        // Then / Assert
        assertFalse(flashcards.isEmpty());
        assertEquals(1, flashcards.size());
        assertEquals(flashcard.getQuestion(), flashcards.get(0).getQuestion());
        assertEquals(flashcard.getAnswer(), flashcards.get(0).getAnswer());
        assertEquals(flashcard.getCategory(), flashcards.get(0).getCategory());
        assertEquals(flashcard.getDifficulty(), flashcards.get(0).getDifficulty());

    }


}
