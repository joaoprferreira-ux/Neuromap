package com.neuromap.controller;

import com.neuromap.repository.TagRepository;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/tags")
public class TagController {
    private final TagRepository tagRepository;

    public TagController(TagRepository tagRepository) {
        this.tagRepository = tagRepository;
    }

    @GetMapping
    public List<Map<String, Object>> getTags() {
        List<Map<String, Object>> tags = new ArrayList<>();
        tagRepository.findAll().forEach(tag -> {
            Map<String, Object> t = new HashMap<>();
            t.put("id", tag.getId());
            t.put("name", tag.getName());
            t.put("description", tag.getDescription() == null ? "" : tag.getDescription());
            tags.add(t);
        });
        return tags;
    }
}