package org.bounty.brain.api.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.*;
import org.bounty.brain.api.enums.DifficultyLevel;

@Builder
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "tb_flash_card")
public class Flashcard {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false, length = 200)
    private String question;
    @Column(nullable = false, length = 200)
    private String answer;
    @Enumerated(EnumType.STRING)
    private DifficultyLevel difficulty;
    @Column(nullable = false, length = 20)
    private String category;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "deck_id", nullable = false)
    @JsonIgnore
    private Deck deck;

}
