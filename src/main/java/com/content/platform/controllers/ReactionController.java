package com.content.platform.controllers;

import com.content.platform.dtos.ApiResponse;
import com.content.platform.dtos.ReactionRequest;
import com.content.platform.entity.PostReaction;
import com.content.platform.services.ReactionService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/reaction")
@RequiredArgsConstructor
public class ReactionController {

    private final ReactionService reactionService;

    @GetMapping("/posts/{postId}")
    public ResponseEntity<List<PostReaction>> getDetails(@PathVariable UUID postId) {

        List<PostReaction> postReactions = reactionService.getDetails(postId);

        return ResponseEntity.ok(postReactions);
    }


    @PostMapping("/posts/{postId}")
    public ResponseEntity<ApiResponse> react(@PathVariable UUID postId,
                                             @RequestBody @Valid ReactionRequest req) {

        reactionService.react(postId, req);

        return ResponseEntity.ok(ApiResponse.success("Reaction added"));
    }

}
