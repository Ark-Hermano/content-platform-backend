package com.content.platform.controllers;

import com.content.platform.dtos.ApiResponse;
import com.content.platform.dtos.CommentRequest;
import com.content.platform.entity.Comment;
import com.content.platform.services.CommentService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/comment")
@RequiredArgsConstructor
public class CommentController {

    private final CommentService commentService;

    @GetMapping("/posts/{postId}")
    public ResponseEntity<List<Comment>> getComments(@PathVariable UUID postId) {

        List<Comment> postReactions = commentService.getComments(postId);

        return ResponseEntity.ok(postReactions);
    }

    @PostMapping("/posts/{postId}")
    public ResponseEntity<ApiResponse> react(@PathVariable UUID postId,
                                             @RequestBody @Valid CommentRequest req) {

        commentService.create(postId, req);

        return ResponseEntity.ok(ApiResponse.success("Comment created"));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteComment(@PathVariable UUID  id) {

        commentService.deleteComment(id);

        return ResponseEntity.noContent().build();
    }

}
