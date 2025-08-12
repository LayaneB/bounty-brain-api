package org.bounty.brain.api.repository;

import org.bounty.brain.api.entity.Flashcard;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface FlashcardRepository extends JpaRepository<Flashcard, Long> {

    List<Flashcard> findAll(Specification<Flashcard> spec);
}
