package org.localyzi.api.dto;

import lombok.Data;
import lombok.NoArgsConstructor;
import org.localyzi.api.Model.Status;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
public class ReservationDto {
    private Long id;
    private LocalDateTime time;
    private Long barberId;
    private Long clientId;
    private Status status;
}

