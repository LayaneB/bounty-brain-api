package org.bounty.brain.api.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import org.bounty.brain.api.enums.DifficultyLevel;

@Getter
@Setter
@Builder
public class FlashcardRequest {
    @NotBlank
    private String question;
    @NotBlank
    private String answer;
    private DifficultyLevel difficulty;
    @NotBlank
    private String category;
}
