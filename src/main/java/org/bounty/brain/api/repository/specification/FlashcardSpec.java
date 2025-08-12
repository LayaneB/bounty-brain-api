package org.bounty.brain.api.repository.specification;

import jakarta.persistence.criteria.Predicate;
import org.bounty.brain.api.enums.DifficultyLevel;
import org.bounty.brain.api.entity.Flashcard;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.List;

public class FlashcardSpec {
    public static Specification<Flashcard> withFilters(Long deckId, DifficultyLevel difficulty, String category) {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            predicates.add(cb.equal(root.get("deck").get("id"), deckId));

            if (difficulty != null) {
                predicates.add(cb.equal(root.get("difficulty"), difficulty));
            }

            if (StringUtils.hasText(category)) {
                predicates.add(cb.like(cb.lower(root.get("category")), "%" + category.toLowerCase() + "%"));
            }


            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }
}
