package org.localyzi.api.service.Interfaces;


import org.localyzi.api.Model.Status;
import org.localyzi.api.dto.ReservationDto;

import java.util.List;

public interface ReservationService {

    ReservationDto createReservation(ReservationDto reservationDto);
    ReservationDto getReservationById(Long id);

    List<ReservationDto> getAllReservations();

    ReservationDto modifyReservation(Long id, ReservationDto reservationDto);
    void deleteReservation(Long id);

    ReservationDto updateReservationStatus(Long id, Status status);


}
