package org.bounty.brain.api.repository;

import org.bounty.brain.api.entity.Deck;
import org.bounty.brain.api.integrationtests.testcontainers.AbstractIntegrationTest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

import java.util.Optional;

import static org.bounty.brain.api.mock.MockFactory.buildDeck;
import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.api.Assertions.assertEquals;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
public class DeckRepositoryTest extends AbstractIntegrationTest {

    @Autowired
    private DeckRepository repository;
    Deck deck;

    @BeforeEach
    public void setUp() {
        // Given / Arrange
        deck = buildDeck();
    }

    @Test
    @DisplayName("Given that there is a deck saved on data base when trying to retrieve it by id should return the deck entity")
    public void findById_returnSuccess() {
        // Given / Arrange
        repository.save(deck);

        // When / Act
        Optional<Deck> deckOpt  = repository.findById(deck.getId());

        // Then / Assert
        assertTrue(deckOpt.isPresent());
        assertEquals(deck.getName(), deckOpt.get().getName());
        assertEquals(deck.getDescription(), deckOpt.get().getDescription());
    }

    @Test
    @DisplayName("Given a non-existent id when trying to retrieve a deck by id should return an empty Optional")
    public void findById_nonExistentId_returnEmpty() {
        // Given / Arrange
        Long noExistentId = 100L;

        // When / Act

        Optional<Deck> deckOpt = repository.findById(noExistentId);

        // Then / Assert
        assertTrue(deckOpt.isEmpty());
    }

    @Test
    @DisplayName("Given a valid deck object when trying to save it should create it on data base")
    public void save_returnSuccess() {

        // When / Act

        Deck deckDB = repository.save(deck);

        // Then / Assert
        assertNotNull(deckDB);
        assertEquals(deck.getName(), deckDB.getName());
        assertEquals(deck.getDescription(), deckDB.getDescription());
    }

    @Test
    @DisplayName("Given a deck with null name when trying to save it should throw an exception")
    public void save_questionIsNull_throwsException() {
        // Given / Arrange
        deck.setName(null);

        //  When / Act and Then / Assert
        assertThrows(Exception.class, () -> repository.save(deck));
    }

    @Test
    @DisplayName("Given a deck with null description when trying to save it should throw an exception")
    public void save_answerIsNull_throwsException() {
        // Given / Arrange
        deck.setDescription(null);

        //  When / Act and Then / Assert
        assertThrows(Exception.class, () -> repository.save(deck));
    }

}
