package org.bounty.brain.api.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.bounty.brain.api.entity.Flashcard;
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

import static org.bounty.brain.api.mock.MockFactory.*;
import static org.hamcrest.CoreMatchers.is;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.willDoNothing;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(FlashCardController.class)
public class FlashCardControllerTest {
    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper mapper;

    @MockitoBean
    private FlashcardService flashcardService;

    @Test
    @DisplayName("Given a crete flashcard request when trying to create it should return success")
    public void create_returnSuccess() throws Exception {
        // Given / Arrange
        long id = 1L;
        Flashcard expected = buildFlashCard();
        given(flashcardService.create(any(), any())).willReturn(expected);

        // When / Act
        ResultActions response = mockMvc.perform(post("/flashcard/deck/{id}", id)
                .contentType(MediaType.APPLICATION_JSON)
                .content(mapper.writeValueAsString(buildFlashcardRequest()))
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
    @DisplayName("Given a update flashcard request when trying to update it should return success")
    public void update_returnSuccess() throws Exception {
        // Given / Arrange
        long id = 1L;
        Flashcard expected = buildFlashCard();
        given(flashcardService.update(any(), any())).willReturn(expected);

        // When / Act
        ResultActions response = mockMvc.perform(put("/flashcard/{id}", id)
                .contentType(MediaType.APPLICATION_JSON)
                .content(mapper.writeValueAsString(buildFlashcardRequest()))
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
    @DisplayName("Given a valid flashcard id when trying to delete it should return success")
    public void delete_returnSuccess() throws Exception {
        // Given / Arrange
        long id = 1L;
        willDoNothing().given(flashcardService).delete(anyLong());

        // When / Act
        ResultActions response = mockMvc.perform(delete("/flashcard/{id}", id));

        //Then / Assert
        response.andDo(print())
                .andExpect(status().isNoContent());
    }

    @Test
    @DisplayName("Given a valid flashcard id when trying to retrieve it should return success")
    public void getById_returnSuccess() throws Exception {
        // Given / Arrange
        long id = 1L;
        Flashcard expected = buildFlashCard();
        given(flashcardService.getById(any())).willReturn(expected);

        // When / Act
        ResultActions response = mockMvc.perform(get("/flashcard/{id}", id));

        //Then / Assert
        response.andDo(print())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.question", is(expected.getQuestion())))
                .andExpect(jsonPath("$.answer", is(expected.getAnswer())))
                .andExpect(jsonPath("$.category", is(expected.getCategory())))
                .andExpect(jsonPath("$.difficulty", is(expected.getDifficulty().name())));
    }

    @Test
    @DisplayName("When trying to retrieve all flashcards should return success")
    public void getAll_returnSuccess() throws Exception {
        // Given / Arrange
        long id = 1L;
        List<Flashcard> expected = List.of(buildFlashCard());
        given(flashcardService.getAll()).willReturn(expected);

        // When / Act
        ResultActions response = mockMvc.perform(get("/flashcard"));

        //Then / Assert
        response.andDo(print())
                .andExpect(status().isOk())
                .andDo(print())
                .andExpect(jsonPath("$.size()", is(expected.size())));
    }
}
