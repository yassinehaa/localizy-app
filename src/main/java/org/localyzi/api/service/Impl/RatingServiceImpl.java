package org.localyzi.api.service.Impl;

import org.localyzi.api.Model.Rating;
import org.localyzi.api.Model.User;
import org.localyzi.api.Repositories.RatingRepository;
import org.localyzi.api.Repositories.UserRepository;
import org.localyzi.api.dto.RatingDto;
import org.localyzi.api.service.Interfaces.RatingService;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class RatingServiceImpl implements RatingService {

    private final RatingRepository ratingRepository;
    private final UserRepository userRepository;

    public RatingServiceImpl(RatingRepository ratingRepository, UserRepository userRepository) {
        this.ratingRepository = ratingRepository;
        this.userRepository = userRepository;
    }

    @Override
    public RatingDto createRating(RatingDto ratingDto) {
        Rating rating = new Rating();
        rating.setStars(ratingDto.getStars());
        rating.setComment(ratingDto.getComment());

        User barber = userRepository.findById(ratingDto.getBarberId())
                .orElseThrow(() -> new RuntimeException("Barber not found"));
        User client = userRepository.findById(ratingDto.getClientId())
                .orElseThrow(() -> new RuntimeException("Client not found"));

        rating.setBarberUser(barber);
        rating.setClientUser(client);

        Rating savedRating = ratingRepository.save(rating);
        return toDto(savedRating);
    }

    @Override
    public RatingDto getRatingById(Long id) {
        Rating rating = ratingRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Rating not found"));
        return toDto(rating);
    }
    @Override
    public RatingDto modifyRating(Long id, RatingDto ratingDto) {
        Rating rating = ratingRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Rating not found"));

        rating.setStars(ratingDto.getStars());
        rating.setComment(ratingDto.getComment());

        Rating updatedRating = ratingRepository.save(rating);
        return toDto(updatedRating);
    }

    @Override
    public List<RatingDto> getAllRatings() {
        return ratingRepository.findAll().stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    @Override
    public void deleteRating(Long id) {
        ratingRepository.deleteById(id);
    }

    private RatingDto toDto(Rating rating) {
        RatingDto dto = new RatingDto();
        dto.setId(rating.getId());
        dto.setStars(rating.getStars());
        dto.setComment(rating.getComment());
        dto.setBarberId(rating.getBarberUser().getId());

        dto.setClientId(rating.getClientUser().getId());
        return dto;
    }
}
