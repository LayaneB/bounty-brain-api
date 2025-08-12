package org.bounty.brain.api.dto;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import org.bounty.brain.api.enums.DifficultyLevel;

@Getter
@Setter
@Builder
public class FlashcardFilter {
    private DifficultyLevel difficulty;
    private String category;
}
