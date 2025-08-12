package org.bounty.brain.api.repository;

import org.bounty.brain.api.entity.Deck;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DeckRepository extends JpaRepository<Deck, Long> {
}
