package com.neuromap.repository;

import com.neuromap.model.Place;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PlaceRepository extends JpaRepository<Place, Long> {
    List<Place> findAllByOrderByCreatedAtDesc();
}
