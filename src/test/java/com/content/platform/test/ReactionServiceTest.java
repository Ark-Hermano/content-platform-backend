package com.content.platform.test;

import com.content.platform.dtos.ReactionRequest;
import com.content.platform.entity.Post;
import com.content.platform.entity.PostReaction;
import com.content.platform.entity.User;
import com.content.platform.enums.ReactionType;
import com.content.platform.repository.PostReactionRepository;
import com.content.platform.repository.PostRepository;
import com.content.platform.repository.UserRepository;
import com.content.platform.services.AuthService;
import com.content.platform.services.ReactionService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ReactionServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PostRepository postRepository;

    @Mock
    private PostReactionRepository postReactionRepository;

    @Mock
    private AuthService authService;

    @InjectMocks
    private ReactionService reactionService;

    private UUID userId = UUID.randomUUID();;

    @Test
    void shouldDeleteReactionWhenSameType() {

        UUID postId = UUID.randomUUID();

        ReactionRequest req = new ReactionRequest();
        req.setType(ReactionType.LIKE);

        User user = new User();
        user.setId(userId);

        PostReaction existing = new PostReaction();
        existing.setType(ReactionType.LIKE);

        Post post = new Post();
        post.setId(postId);

        when(authService.getAuthenticatedUser()).thenReturn(user);
        when(postRepository.findById(postId)).thenReturn(Optional.of(post));
        when(postReactionRepository.findByPostIdAndUserId(postId, userId))
                .thenReturn(Optional.of(existing));

        reactionService.react(postId, req);

        verify(postReactionRepository).delete(existing);
        verify(postReactionRepository, never()).save(any());
    }

    @Test
    void shouldUpdateReactionWhenDifferentType() {

        UUID postId = UUID.randomUUID();

        ReactionRequest req = new ReactionRequest();
        req.setType(ReactionType.DISLIKE);

        User user = new User();
        user.setId(userId);

        PostReaction existing = new PostReaction();
        existing.setType(ReactionType.LIKE);

        Post post = new Post();
        post.setId(postId);

        when(authService.getAuthenticatedUser()).thenReturn(user);
        when(postRepository.findById(postId)).thenReturn(Optional.of(post));
        when(postReactionRepository.findByPostIdAndUserId(postId, userId))
                .thenReturn(Optional.of(existing));

        reactionService.react(postId, req);

        assertEquals(ReactionType.DISLIKE, existing.getType());
        verify(postReactionRepository, never()).save(any());
    }

    @Test
    void shouldCreateReactionWhenNotExists() {

        UUID postId = UUID.randomUUID();

        ReactionRequest req = new ReactionRequest();
        req.setType(ReactionType.LIKE);

        User user = new User();
        user.setId(userId);

        Post post = new Post();
        post.setId(postId);

        when(authService.getAuthenticatedUser()).thenReturn(user);
        when(postRepository.findById(postId)).thenReturn(Optional.of(post));
        when(postReactionRepository.findByPostIdAndUserId(postId, userId))
                .thenReturn(Optional.empty());

        reactionService.react(postId, req);

        verify(postReactionRepository).save(any(PostReaction.class));
    }

    @Test
    void shouldThrowWhenUserNotFound() {

        UUID postId = UUID.randomUUID();

        ReactionRequest req = new ReactionRequest();
        req.setType(ReactionType.LIKE);

        when(authService.getAuthenticatedUser()).thenThrow(new NoSuchElementException("User not found"));

        assertThrows(NoSuchElementException.class,
                () -> reactionService.react(postId, req));
    }

    @Test
    void shouldReturnReactions() {
        UUID postId = UUID.randomUUID();

        when(postReactionRepository.findByPostId(postId))
                .thenReturn(List.of(new PostReaction()));

        List<PostReaction> result = reactionService.getDetails(postId);

        assertEquals(1, result.size());
    }

}