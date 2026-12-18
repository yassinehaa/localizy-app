package org.localyzi.api.dto;

import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class RatingDto {
    private Long id;
    private int stars;
    private String comment;
    private Long barberId;
    private Long clientId;
}
