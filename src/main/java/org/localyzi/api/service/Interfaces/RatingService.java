package org.localyzi.api.service.Interfaces;

import org.localyzi.api.dto.RatingDto;
import java.util.List;

public interface RatingService {
    RatingDto createRating(RatingDto ratingDto);
    RatingDto getRatingById(Long id);
    RatingDto modifyRating(Long id, RatingDto ratingDto);
    List<RatingDto> getAllRatings();
    void deleteRating(Long id);
}