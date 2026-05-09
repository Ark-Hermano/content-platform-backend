package com.content.platform.services;

import com.content.platform.dtos.ReactionRequest;
import com.content.platform.entity.Post;
import com.content.platform.entity.PostReaction;
import com.content.platform.entity.User;
import com.content.platform.repository.PostReactionRepository;
import com.content.platform.repository.PostRepository;
import org.springframework.stereotype.Service;
import lombok.RequiredArgsConstructor;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ReactionService {

    private final PostRepository postRepository;

    private final PostReactionRepository postReactionRepository;

    private final AuthService authService;


    public List<PostReaction> getDetails(UUID postId) {

        List<PostReaction> postReactions = postReactionRepository.findByPostId(postId);

        return postReactions;
    }

    @Transactional
    public void react(UUID postId, ReactionRequest req) {

        if (req.getType() == null) {
            throw new RuntimeException("Reaction type is required");
        }

        User user = authService.getAuthenticatedUser();

        Post post = postRepository.findById(postId)
                .orElseThrow(() -> new RuntimeException("Post not found"));

        Optional<PostReaction> existing =
                postReactionRepository.findByPostIdAndUserId(postId, user.getId());

        if (existing.isPresent()) {
            PostReaction reaction = existing.get();

            if (reaction.getType() == req.getType()) {
                postReactionRepository.delete(reaction);
            } else {
                reaction.setType(req.getType());
            }

            return;
        }

            PostReaction reaction = new PostReaction();

            reaction.setPost(post);
            reaction.setUser(user);
            reaction.setType(req.getType());

            postReactionRepository.save(reaction);
    }
}
