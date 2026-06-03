package com.neuromap.controller;

import com.neuromap.model.AppUser;
import com.neuromap.model.Place;
import com.neuromap.repository.PlaceRepository;
import com.neuromap.repository.UserRepository;
import com.neuromap.service.TagService;
import com.neuromap.service.ReviewService;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import java.security.Principal;
import java.util.List;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/places")
public class PlaceController {
    private final PlaceRepository placeRepository;
    private final UserRepository userRepository;
    private final TagService tagService;
    private final ReviewService reviewService;

    public PlaceController(PlaceRepository placeRepository, UserRepository userRepository, TagService tagService, ReviewService reviewService) {
        this.placeRepository = placeRepository;
        this.userRepository = userRepository;
        this.tagService = tagService;
        this.reviewService = reviewService;
    }

    @GetMapping
    public List<Map<String, Object>> getAllPlaces() {
        return placeRepository.findAllByOrderByCreatedAtDesc().stream().map(place -> {
            var reviews = reviewService.approvedReviewsForPlace(place.getId()).stream().map(r -> Map.<String, Object>ofEntries(
                    Map.entry("username", r.getUser().getUsername()),
                    Map.entry("rating", r.getRating()),
                    Map.entry("comment", r.getComment()),
                    Map.entry("createdAt", r.getCreatedAt().toString())
            )).toList();

            return Map.<String, Object>ofEntries(
                    Map.entry("id", place.getId()),
                    Map.entry("name", place.getName()),
                    Map.entry("latitude", place.getLatitude()),
                    Map.entry("longitude", place.getLongitude()),
                    Map.entry("noiseLevel", place.getNoiseLevel()),
                    Map.entry("lightLevel", place.getLightLevel()),
                    Map.entry("crowdLevel", place.getCrowdLevel()),
                    Map.entry("notes", place.getNotes() == null ? "" : place.getNotes()),
                    Map.entry("createdAt", place.getCreatedAt() == null ? "" : place.getCreatedAt().toString()),
                    Map.entry("username", place.getUser() == null ? "anon" : place.getUser().getUsername()),
                    Map.entry("tags", place.getTags().stream().map(t -> t.getName()).sorted().toList()),
                    Map.entry("reviews", reviews)
            );
        }).toList();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Map<String, Object> createPlace(@RequestBody PlaceRequest request, Principal principal) {
        AppUser user = userRepository.findByUsername(principal.getName())
                .orElseThrow(() -> new IllegalArgumentException("Utilizador autenticado nao encontrado."));

        Place place = new Place();
        place.setName(request.name());
        place.setLatitude(request.latitude());
        place.setLongitude(request.longitude());
        place.setNoiseLevel(request.noiseLevel());
        place.setLightLevel(request.lightLevel());
        place.setCrowdLevel(request.crowdLevel());
        place.setNotes(request.notes());
        place.setUser(user);
        place.setTags(tagService.resolveTags(request.tagsCsv()));

        Place saved = placeRepository.save(place);
        return Map.of("id", saved.getId(), "name", saved.getName());
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deletePlace(@PathVariable Long id) {
        placeRepository.deleteById(id);
    }

    public record PlaceRequest(
            @NotBlank String name,
            double latitude,
            double longitude,
            @Min(1) @Max(5) int noiseLevel,
            @Min(1) @Max(5) int lightLevel,
            @Min(1) @Max(5) int crowdLevel,
            String notes,
            String tagsCsv
    ) {}
}