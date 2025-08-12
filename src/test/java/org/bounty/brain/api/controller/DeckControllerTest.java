package org.bounty.brain.api.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.bounty.brain.api.entity.Deck;
import org.bounty.brain.api.entity.Flashcard;
import org.bounty.brain.api.enums.DifficultyLevel;
import org.bounty.brain.api.service.DeckService;
import org.bounty.brain.api.service.FlashcardService;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;


import java.util.List;

import static org.hamcrest.CoreMatchers.*;
import static org.bounty.brain.api.mock.MockFactory.*;
import static org.mockito.BDDMockito.*;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;

@WebMvcTest
public class DeckControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper mapper;

    @MockitoBean
    private DeckService deckService;
    @MockitoBean
    private FlashcardService flashcardService;

    @Test
    @DisplayName("Given a crete deck request when trying to create it should return success")
    public void createDeck_returnSuccess() throws Exception {
        // Given / Arrange
        Deck expected = buildDeck();
        given(deckService.create(any())).willReturn(expected);

        // When / Act
        ResultActions response = mockMvc.perform(post("/deck")
                .contentType(MediaType.APPLICATION_JSON)
                .content(mapper.writeValueAsString(buildDeckRequest()))
        );

        //Then / Assert
        response.andDo(print())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name", is(expected.getName())))
                .andExpect(jsonPath("$.description", is(expected.getDescription())));
    }

    @Test
    @DisplayName("Given a update deck request when trying to update it should return success")
    public void update_returnSuccess() throws Exception {
        // Given / Arrange
        long id = 1L;
        Deck expected = buildDeck();
        given(deckService.update(any(), any())).willReturn(expected);

        // When / Act
        ResultActions response = mockMvc.perform(put("/deck/{id}", id)
                .contentType(MediaType.APPLICATION_JSON)
                .content(mapper.writeValueAsString(buildDeckRequest()))
        );

        //Then / Assert
        response.andDo(print())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name", is(expected.getName())))
                .andExpect(jsonPath("$.description", is(expected.getDescription())));
    }

    @Test
    @DisplayName("Given a valid deck id when trying to delete it should return success")
    public void delete_returnSuccess() throws Exception {
        // Given / Arrange
        long id = 1L;
        willDoNothing().given(deckService).delete(anyLong());

        // When / Act
        ResultActions response = mockMvc.perform(delete("/deck/{id}", id));

        //Then / Assert
        response.andDo(print())
                .andExpect(status().isNoContent());
    }

    @Test
    @DisplayName("Given a valid deck id when trying to retrieve it should return success")
    public void getById_returnSuccess() throws Exception {
        // Given / Arrange
        long id = 1L;
        Deck expected = buildDeck();
        given(deckService.getById(any())).willReturn(expected);

        // When / Act
        ResultActions response = mockMvc.perform(get("/deck/{id}", id));

        //Then / Assert
        response.andDo(print())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name", is(expected.getName())))
                .andExpect(jsonPath("$.description", is(expected.getDescription())));
    }

    @Test
    @DisplayName("When trying to retrieve all decks should return success")
    public void getAll_returnSuccess() throws Exception {
        // Given / Arrange
        long id = 1L;
        List<Deck> expected = List.of(buildDeck());
        given(deckService.getAll()).willReturn(expected);

        // When / Act
        ResultActions response = mockMvc.perform(get("/deck"));

        //Then / Assert
        response.andDo(print())
                .andExpect(status().isOk())
                .andDo(print())
                .andExpect(jsonPath("$.size()", is(expected.size())));
    }

    @Test
    @DisplayName("Given a flashcard when trying to add it to a deck should return success")
    public void addFlashcard_returnSuccess() throws Exception {
        // Given / Arrange
        long deckId = 1L;
        Flashcard expected = buildFlashCard();
        given(flashcardService.create(any(), any())).willReturn(expected);

        // When / Act
        ResultActions response = mockMvc.perform(post("/deck/{id}/flashcard", deckId)
                .contentType(MediaType.APPLICATION_JSON)
                .content(mapper.writeValueAsString(buildFlashCard()))
        );

        //Then / Assert
        response.andDo(print())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.question", is(expected.getQuestion())))
                .andExpect(jsonPath("$.answer", is(expected.getAnswer())))
                .andExpect(jsonPath("$.category", is(expected.getCategory())))
                .andExpect(jsonPath("$.difficulty", is(expected.getDifficulty().name())));
    }

    @Test
    @DisplayName("Given a deck when trying to retrieve all its flashcards should return success")
    public void getDeckFlashcards_returnSuccess() throws Exception {
        // Given / Arrange
        long deckId = 1L;
        List<Flashcard> expected = List.of(buildFlashCard());
        given(flashcardService.search(any(), any(), any())).willReturn(expected);

        // When / Act
        ResultActions response = mockMvc.perform(get("/deck/{id}/flashcard", deckId)
                .param("difficulty", DifficultyLevel.EASY.name())
                .param("category", "Personagens")
        );

        //Then / Assert
        response.andDo(print())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.size()", is(expected.size())));
    }


}
