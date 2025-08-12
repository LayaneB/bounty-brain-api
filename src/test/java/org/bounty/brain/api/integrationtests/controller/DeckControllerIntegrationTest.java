package org.bounty.brain.api.integrationtests.controller;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.restassured.builder.RequestSpecBuilder;
import io.restassured.filter.log.LogDetail;
import io.restassured.filter.log.RequestLoggingFilter;
import io.restassured.filter.log.ResponseLoggingFilter;
import io.restassured.specification.RequestSpecification;
import org.bounty.brain.api.dto.DeckRequest;
import org.bounty.brain.api.dto.FlashcardRequest;
import org.bounty.brain.api.entity.Deck;
import org.bounty.brain.api.entity.Flashcard;
import org.bounty.brain.api.integrationtests.testcontainers.AbstractIntegrationTest;
import org.junit.jupiter.api.*;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.Arrays;
import java.util.List;

import static io.restassured.RestAssured.given;
import static org.bounty.brain.api.mock.Constants.*;
import static org.bounty.brain.api.mock.MockFactory.*;
import static org.junit.jupiter.api.Assertions.*;

@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.DEFINED_PORT)
public class DeckControllerIntegrationTest extends AbstractIntegrationTest {
    private static RequestSpecification specification;
    private static ObjectMapper objectMapper;

    private static Deck deck;

    private static Flashcard flashcard;

    @BeforeAll
    public static void setup() {

        // Given / Arrange
        objectMapper = new ObjectMapper();
        objectMapper.disable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES);

        specification = new RequestSpecBuilder()
                .setBasePath("/deck")
                .setPort(SERVER_PORT)
                .addFilter(new RequestLoggingFilter(LogDetail.ALL))
                .addFilter(new ResponseLoggingFilter(LogDetail.ALL))
                .build();

        deck = buildDeck();
    }

    @Test
    @Order(1)
    @DisplayName("Given a create deck request when trying to create it should return success")
    void createDeck_success() throws JsonProcessingException {
        // Given / Arrange
        DeckRequest request = buildDeckRequest();

        // When / Act & Then / Assert
        var content = given().spec(specification)
                .contentType(CONTENT_TYPE_JSON)
                .body(request)
                .when()
                    .post()
                .then()
                    .statusCode(200)
                .extract()
                    .body()
                    .asString();

        Deck createdDeck = objectMapper.readValue(content, Deck.class);
        deck = createdDeck;

        assertNotNull(createdDeck);

        assertNotNull(createdDeck.getId());
        assertNotNull(createdDeck.getName());
        assertNotNull(createdDeck.getDescription());

        assertTrue(createdDeck.getId() > 0);
        assertEquals(request.getName(), createdDeck.getName());
        assertEquals(request.getDescription(), createdDeck.getDescription());
    }

    @Test
    @Order(2)
    @DisplayName("Given a update deck request when trying to update it should return success")
    public void update_returnSuccess() throws JsonProcessingException {
        // Given / Arrange
        DeckRequest request = buildDeckRequest();
        request.setName(UPDATE_DECK_NAME);

        // When / Act & Then / Assert
        var content = given().spec(specification)
                .pathParam("id", deck.getId())
                .contentType(CONTENT_TYPE_JSON)
                .body(request)
                .when()
                    .put("{id}")
                .then()
                    .statusCode(200)
                .extract()
                    .body()
                    .asString();

        Deck updatedDeck = objectMapper.readValue(content, Deck.class);
        deck = updatedDeck;

        assertNotNull(updatedDeck);

        assertNotNull(updatedDeck.getId());
        assertNotNull(updatedDeck.getName());
        assertNotNull(updatedDeck.getDescription());

        assertTrue(updatedDeck.getId() > 0);
        assertEquals(request.getName(), updatedDeck.getName());
        assertEquals(request.getDescription(), updatedDeck.getDescription());
    }

    @Test
    @Order(3)
    @DisplayName("Given a valid deck id when trying to retrieve it should return success")
    public void getById_returnSuccess() throws JsonProcessingException {
        // Given / Arrange
        long id = deck.getId();

        // When / Act & Then / Assert
        var content = given().spec(specification)
                .pathParam("id", id)
                .when()
                    .get("{id}")
                .then()
                    .statusCode(200)
                .extract()
                    .body()
                    .asString();

        Deck foundDeck = objectMapper.readValue(content, Deck.class);

        assertNotNull(foundDeck);

        assertNotNull(foundDeck.getId());
        assertNotNull(foundDeck.getName());
        assertNotNull(foundDeck.getDescription());

        assertTrue(foundDeck.getId() > 0);
        assertEquals(UPDATE_DECK_NAME, foundDeck.getName());
        assertEquals(deck.getDescription(), foundDeck.getDescription());
    }

    @Test
    @Order(4)
    @DisplayName("When trying to retrieve all decks should return success")
    public void getAll_returnSuccess() throws JsonProcessingException {
        // Given / Arrange

        // When / Act & Then / Assert
        var content = given().spec(specification)
                .when()
                    .get()
                .then()
                    .statusCode(200)
                .extract()
                    .body()
                    .asString();

        Deck[] deckArray = objectMapper.readValue(content, Deck[].class);
        List<Deck> decks = Arrays.asList(deckArray);

        Deck foundFirstDeck = decks.get(0);

        assertNotNull(foundFirstDeck);

        assertNotNull(foundFirstDeck.getId());
        assertNotNull(foundFirstDeck.getName());
        assertNotNull(foundFirstDeck.getDescription());

        assertTrue(foundFirstDeck.getId() > 0);
        assertEquals(UPDATE_DECK_NAME, foundFirstDeck.getName());
        assertEquals(deck.getDescription(), foundFirstDeck.getDescription());
    }

    @Test
    @Order(5)
    @DisplayName("Given a add flashcard request when trying to add it to a deck should return success")
    public void addFlashcard_returnSuccess() throws JsonProcessingException {
        // Given / Arrange
        long deckId = deck.getId();
        FlashcardRequest request = buildFlashcardRequest();

        // When / Act & Then / Assert
        var content =
                given().spec(specification)
                    .contentType(CONTENT_TYPE_JSON)
                    .pathParam("deckId", deckId)
                    .body(request)
                .when()
                    .post("{deckId}/flashcard")
                .then()
                    .statusCode(200)
                .extract()
                    .body()
                    .asString();

        Flashcard addedFlashcard = objectMapper.readValue(content, Flashcard.class);

        flashcard = addedFlashcard;

        assertNotNull(addedFlashcard);

        assertNotNull(addedFlashcard.getId());
        assertNotNull(addedFlashcard.getQuestion());
        assertNotNull(addedFlashcard.getAnswer());
        assertNotNull(addedFlashcard.getCategory());
        assertNotNull(addedFlashcard.getDifficulty());

        assertTrue(addedFlashcard.getId() > 0);
        assertEquals(request.getQuestion(), addedFlashcard.getQuestion());
        assertEquals(request.getAnswer(), addedFlashcard.getAnswer());
        assertEquals(request.getCategory(), addedFlashcard.getCategory());
        assertEquals(request.getDifficulty(), addedFlashcard.getDifficulty());
    }

    @Test
    @Order(6)
    @DisplayName("Given a deck when trying to retrieve all its flashcards should return success")
    public void getDeckFlashcards_returnSuccess() throws JsonProcessingException {
        // Given / Arrange
        long deckId = deck.getId();

        // When / Act & Then / Assert
        var content =
                given().spec(specification)
                    .pathParam("deckId", deckId)
                .when()
                    .get("{deckId}/flashcard")
                .then()
                    .statusCode(200)
                .extract()
                    .body()
                    .asString();

        Flashcard[] flashcardArray = objectMapper.readValue(content, Flashcard[].class);
        List<Flashcard> flashcards = Arrays.asList(flashcardArray);

        Flashcard firstOne = flashcards.get(0);

        assertNotNull(firstOne);

        assertNotNull(firstOne.getId());
        assertNotNull(firstOne.getQuestion());
        assertNotNull(firstOne.getAnswer());
        assertNotNull(firstOne.getCategory());
        assertNotNull(firstOne.getDifficulty());

        assertTrue(firstOne.getId() > 0);
        assertEquals(flashcard.getQuestion(), firstOne.getQuestion());
        assertEquals(flashcard.getAnswer(), firstOne.getAnswer());
        assertEquals(flashcard.getCategory(), firstOne.getCategory());
        assertEquals(flashcard.getDifficulty(), firstOne.getDifficulty());
    }


    @Test
    @Order(7)
    @DisplayName("Given a valid deck id when trying to delete it should return success")
    public void delete_returnSuccess() {
        given().spec(specification)
                    .pathParam("id", deck.getId())
                .when()
                    .delete("{id}")
                .then()
                    .statusCode(204);
    }
}
