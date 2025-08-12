package org.bounty.brain.api.mock;

import org.bounty.brain.api.dto.DeckRequest;
import org.bounty.brain.api.dto.FlashcardRequest;
import org.bounty.brain.api.enums.DifficultyLevel;
import org.bounty.brain.api.entity.Deck;
import org.bounty.brain.api.entity.Flashcard;

import static org.bounty.brain.api.mock.Constants.*;

public class MockFactory {

    public static Flashcard buildFlashCard() {
        return Flashcard.builder()
                .difficulty(DifficultyLevel.EASY)
                .question(FLASHCARD_EASY_QUESTION)
                .answer(FLASHCARD_EASY_ANSWER)
                .category(FLASHCARD_DEFAULT_CATEGORY)
                .build();
    }

    public static Deck buildDeck() {
        return Deck.builder()
                .name(DECK_NAME)
                .description(DECK_DESCRIPTION)
                .build();
    }

    public static FlashcardRequest buildFlashcardRequest() {
        return FlashcardRequest.builder()
                .question(FLASHCARD_EASY_QUESTION)
                .answer(FLASHCARD_EASY_ANSWER)
                .category(FLASHCARD_DEFAULT_CATEGORY)
                .difficulty(DifficultyLevel.EASY)
                .build();
    }

    public static DeckRequest buildDeckRequest() {
        return DeckRequest.builder()
                .name(DECK_NAME)
                .description(DECK_DESCRIPTION)
                .build();
    }

}
