package org.bounty.brain.api.integrationtests.controller;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.restassured.builder.RequestSpecBuilder;
import io.restassured.filter.log.LogDetail;
import io.restassured.filter.log.RequestLoggingFilter;
import io.restassured.filter.log.ResponseLoggingFilter;
import io.restassured.specification.RequestSpecification;
import org.bounty.brain.api.dto.FlashcardRequest;
import org.bounty.brain.api.entity.Deck;
import org.bounty.brain.api.entity.Flashcard;
import org.bounty.brain.api.enums.DifficultyLevel;
import org.bounty.brain.api.integrationtests.testcontainers.AbstractIntegrationTest;
import org.bounty.brain.api.repository.DeckRepository;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.Arrays;
import java.util.List;

import static io.restassured.RestAssured.given;
import static org.bounty.brain.api.mock.Constants.CONTENT_TYPE_JSON;
import static org.bounty.brain.api.mock.Constants.SERVER_PORT;
import static org.bounty.brain.api.mock.MockFactory.buildDeck;
import static org.bounty.brain.api.mock.MockFactory.buildFlashcardRequest;
import static org.junit.jupiter.api.Assertions.*;

@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.DEFINED_PORT)
public class FlashcardControllerIntegrationTest extends AbstractIntegrationTest {
    private static RequestSpecification specification;
    private static ObjectMapper objectMapper;
    @Autowired
    private DeckRepository deckRepository;

    private static Deck deck;

    private static Flashcard flashcard;

    @BeforeAll
    public static void setup() {

        // Given / Arrange
        objectMapper = new ObjectMapper();
        objectMapper.disable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES);

        specification = new RequestSpecBuilder()
                .setBasePath("/flashcard")
                .setPort(SERVER_PORT)
                .addFilter(new RequestLoggingFilter(LogDetail.ALL))
                .addFilter(new ResponseLoggingFilter(LogDetail.ALL))
                .build();

    }

    @Test
    @Order(1)
    @DisplayName("Given a crete flashcard request when trying to create it should return success")
    void createFlashcard_success() throws JsonProcessingException {
        // Given / Arrange
        deck = deckRepository.save(buildDeck());
        FlashcardRequest request = buildFlashcardRequest();

        // When / Act & Then / Assert
        var content =
                given().spec(specification)
                    .contentType(CONTENT_TYPE_JSON)
                    .pathParam("deckId", deck.getId())
                    .body(request)
                .when()
                    .post("/deck/{deckId}")
                .then()
                    .statusCode(200)
                .extract()
                    .body()
                    .asString();

        flashcard = objectMapper.readValue(content, Flashcard.class);
        assertNotNull(flashcard);

        assertNotNull(flashcard.getId());
        assertNotNull(flashcard.getQuestion());
        assertNotNull(flashcard.getAnswer());
        assertNotNull(flashcard.getCategory());
        assertNotNull(flashcard.getDifficulty());

        assertTrue(flashcard.getId() > 0);
        assertEquals(request.getQuestion(), flashcard.getQuestion());
        assertEquals(request.getAnswer(), flashcard.getAnswer());
        assertEquals(request.getCategory(), flashcard.getCategory());
        assertEquals(request.getDifficulty(), flashcard.getDifficulty());
    }

    @Test
    @Order(2)
    @DisplayName("Given a update flashcard request when trying to update it should return success")
    public void update_returnSuccess() throws JsonProcessingException {
        // Given / Arrange
        FlashcardRequest request = buildFlashcardRequest();
        request.setDifficulty(DifficultyLevel.EXPERT);

        // When / Act & Then / Assert
        var content =
                given().spec(specification)
                    .pathParam("id", flashcard.getId())
                    .contentType(CONTENT_TYPE_JSON)
                    .body(request)
                .when()
                .   put("{id}")
                .then()
                    .statusCode(200)
                .extract()
                    .body()
                    .asString();

        flashcard = objectMapper.readValue(content, Flashcard.class);
        assertNotNull(flashcard);

        assertNotNull(flashcard.getId());
        assertNotNull(flashcard.getQuestion());
        assertNotNull(flashcard.getAnswer());
        assertNotNull(flashcard.getCategory());
        assertNotNull(flashcard.getDifficulty());

        assertTrue(flashcard.getId() > 0);
        assertEquals(request.getQuestion(), flashcard.getQuestion());
        assertEquals(request.getAnswer(), flashcard.getAnswer());
        assertEquals(request.getCategory(), flashcard.getCategory());
        assertEquals(request.getDifficulty(), flashcard.getDifficulty());
    }

    @Test
    @Order(3)
    @DisplayName("Given a valid flashcard id when trying to retrieve it should return success")
    public void getById_returnSuccess() throws JsonProcessingException {
        // Given / Arrange
        long id = flashcard.getId();

        // When / Act & Then / Assert
        var content =
                given().spec(specification)
                    .pathParam("id", id)
                .when()
                    .get("{id}")
                .then()
                    .statusCode(200)
                .extract()
                    .body()
                    .asString();

        Flashcard flashcardFound = objectMapper.readValue(content, Flashcard.class);
        assertNotNull(flashcardFound);

        assertNotNull(flashcardFound.getId());
        assertNotNull(flashcardFound.getQuestion());
        assertNotNull(flashcardFound.getAnswer());
        assertNotNull(flashcardFound.getCategory());
        assertNotNull(flashcardFound.getDifficulty());

        assertTrue(flashcardFound.getId() > 0);
        assertEquals(flashcard.getQuestion(), flashcardFound.getQuestion());
        assertEquals(flashcard.getAnswer(), flashcardFound.getAnswer());
        assertEquals(flashcard.getCategory(), flashcardFound.getCategory());
        assertEquals(flashcard.getDifficulty(), flashcardFound.getDifficulty());
    }

    @Test
    @Order(4)
    @DisplayName("When trying to retrieve all flashcards should return success")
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

        Flashcard[] flashcardArray = objectMapper.readValue(content, Flashcard[].class);
        List<Flashcard> flashcards = Arrays.asList(flashcardArray);

        Flashcard flashcardFound = flashcards.get(0);

        assertNotNull(flashcardFound);

        assertNotNull(flashcardFound.getId());
        assertNotNull(flashcardFound.getQuestion());
        assertNotNull(flashcardFound.getAnswer());
        assertNotNull(flashcardFound.getCategory());
        assertNotNull(flashcardFound.getDifficulty());

        assertTrue(flashcardFound.getId() > 0);
        assertEquals(flashcard.getQuestion(), flashcardFound.getQuestion());
        assertEquals(flashcard.getAnswer(), flashcardFound.getAnswer());
        assertEquals(flashcard.getCategory(), flashcardFound.getCategory());
        assertEquals(flashcard.getDifficulty(), flashcardFound.getDifficulty());
    }

    @Test
    @Order(7)
    @DisplayName("Given a valid flashcard id when trying to delete it should return success")
    public void delete_returnSuccess() {
        given().spec(specification)
                .pathParam("id", flashcard.getId())
                .when()
                .delete("{id}")
                .then()
                .statusCode(204);
    }
}
