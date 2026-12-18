package org.localyzi.api.controller;

import org.localyzi.api.dto.RatingDto;
import org.localyzi.api.service.Interfaces.RatingService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/ratings")
@CrossOrigin("*")
public class RatingController {

    private final RatingService ratingService;

    public RatingController(RatingService ratingService) {
        this.ratingService = ratingService;
    }

    @PostMapping
    public ResponseEntity<RatingDto> createRating(@RequestBody RatingDto ratingDto) {
        RatingDto createdRating = ratingService.createRating(ratingDto);
        return new ResponseEntity<>(createdRating, HttpStatus.CREATED);
    }

    @GetMapping("/{id}")
    public ResponseEntity<RatingDto> getRatingById(@PathVariable Long id) {
        RatingDto ratingDto = ratingService.getRatingById(id);
        return ResponseEntity.ok(ratingDto);
    }
    @PutMapping("/{id}")
    public ResponseEntity<RatingDto> modifyRating(@PathVariable Long id, @RequestBody RatingDto ratingDto) {
        RatingDto updatedRating = ratingService.modifyRating(id, ratingDto);
        return ResponseEntity.ok(updatedRating);
    }

    @GetMapping
    public ResponseEntity<List<RatingDto>> getAllRatings() {
        List<RatingDto> ratings = ratingService.getAllRatings();
        return ResponseEntity.ok(ratings);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteRating(@PathVariable Long id) {
        ratingService.deleteRating(id);
        return ResponseEntity.noContent().build();
    }
}
