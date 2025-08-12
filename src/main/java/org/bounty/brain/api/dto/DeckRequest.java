package org.bounty.brain.api.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Builder
public class DeckRequest {
    @NotBlank
    private String name;
    @NotBlank
    private String description;
}
