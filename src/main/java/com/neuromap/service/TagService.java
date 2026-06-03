package com.neuromap.service;

import com.neuromap.model.Tag;
import com.neuromap.repository.TagRepository;
import java.util.Arrays;
import java.util.Set;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;

@Service
public class TagService {
    private final TagRepository tagRepository;

    public TagService(TagRepository tagRepository) {
        this.tagRepository = tagRepository;
    }

    public Set<Tag> resolveTags(String tagsCsv) {
        if (tagsCsv == null || tagsCsv.isBlank()) return Set.of();
        return Arrays.stream(tagsCsv.split(","))
                .map(String::trim)
                .filter(s -> !s.isBlank())
                .map(name -> tagRepository.findByNameIgnoreCase(name).orElseGet(() -> {
                    Tag tag = new Tag();
                    tag.setName(name);
                    return tagRepository.save(tag);
                }))
                .collect(Collectors.toSet());
    }
}