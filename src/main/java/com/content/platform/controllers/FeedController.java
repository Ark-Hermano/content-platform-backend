package com.content.platform.controllers;

import com.content.platform.dtos.FeedResponse;
import com.content.platform.services.PostService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import lombok.RequiredArgsConstructor;

import java.time.LocalDateTime;

@RestController
@RequestMapping("/feed")
@RequiredArgsConstructor
public class FeedController {

    private final PostService postService;

    @GetMapping
    public ResponseEntity<FeedResponse> getFeed(
            @RequestParam(required = false) LocalDateTime cursor,
            @RequestParam(defaultValue = "10") int limit
    ) {
        return ResponseEntity.ok(postService.feed(cursor, limit));
    }
}
