package org.localyzi.api.service.Impl;


import org.localyzi.api.Model.Reservation;
import org.localyzi.api.Model.Status;
import org.localyzi.api.Repositories.ReservationRepository;
import org.localyzi.api.Repositories.UserRepository;
import org.localyzi.api.dto.ReservationDto;
import org.localyzi.api.service.Interfaces.ReservationService;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class ReservationServiceImpl implements ReservationService {
    private final ReservationRepository reservationRepository;
    private final UserRepository userRepository;

    public ReservationServiceImpl(ReservationRepository reservationRepository, UserRepository userRepository) {
        this.reservationRepository = reservationRepository;
        this.userRepository = userRepository;
    }

    @Override
    public ReservationDto createReservation(ReservationDto reservationDto) {
        Reservation reservation = new Reservation();
        reservation.setTime(reservationDto.getTime());
        reservation.setBarberUser(userRepository.findById(reservationDto.getBarberId())
                .orElseThrow(() -> new RuntimeException("Barber not found")));
        reservation.setClientUser(userRepository.findById(reservationDto.getClientId())
                .orElseThrow(() -> new RuntimeException("Client not found")));
        Reservation savedReservation = reservationRepository.save(reservation);
        return toDto(savedReservation);
    }

    @Override
    public ReservationDto getReservationById(Long id) {
        Reservation reservation = reservationRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Reservation not found"));
        return toDto(reservation);
    }

    @Override
    public List<ReservationDto> getAllReservations() {
        return reservationRepository.findAll().stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    @Override
    public ReservationDto modifyReservation(Long id, ReservationDto reservationDto) {
        Reservation reservation = reservationRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Reservation not found"));
        reservation.setTime(reservationDto.getTime());
        reservation.setStatus(reservationDto.getStatus());
        Reservation updatedReservation = reservationRepository.save(reservation);
        return toDto(updatedReservation);
    }

    @Override
    public void deleteReservation(Long id) {
        Reservation reservation = reservationRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Reservation not found"));
        reservationRepository.delete(reservation);
    }

    @Override
    public ReservationDto updateReservationStatus(Long id, Status status) {
        Reservation reservation = reservationRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Reservation not found"));
        reservation.setStatus(status);
        Reservation updatedReservation = reservationRepository.save(reservation);
        return toDto(updatedReservation);
    }


    private ReservationDto toDto(Reservation reservation) {
        ReservationDto dto = new ReservationDto();
        dto.setId(reservation.getId());
        dto.setTime(reservation.getTime());
        dto.setBarberId(reservation.getBarberUser().getId());
        dto.setClientId(reservation.getClientUser().getId());
        dto.setStatus(reservation.getStatus());
        return dto;


    }


}
