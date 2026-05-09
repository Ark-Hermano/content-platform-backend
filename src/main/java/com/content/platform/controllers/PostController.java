package com.content.platform.controllers;

import com.content.platform.dtos.ApiResponse;
import com.content.platform.dtos.PostResponse;
import com.content.platform.services.PostService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import lombok.RequiredArgsConstructor;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/post")
@RequiredArgsConstructor
public class PostController {

    private final PostService postService;

    @GetMapping("/user/{id}")
    public ResponseEntity<List<PostResponse>> listById() {

        List<PostResponse> posts = postService.listById();

        return ResponseEntity.ok(posts);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteMedia(@PathVariable UUID id) {

        postService.deletePost(id);

        return ResponseEntity.noContent().build();
    }

    @PostMapping("/upload")
    public ResponseEntity<ApiResponse> upload(@RequestParam("file") MultipartFile file) {

        postService.upload(file);

        return ResponseEntity.ok(ApiResponse.success("Upload successful"));
    }


}
