package com.content.platform.test;


import com.content.platform.dtos.CommentRequest;
import com.content.platform.entity.Comment;
import com.content.platform.entity.Post;
import com.content.platform.entity.User;
import com.content.platform.repository.CommentRepository;
import com.content.platform.repository.PostRepository;
import com.content.platform.repository.UserRepository;
import com.content.platform.services.AuthService;
import com.content.platform.services.CommentService;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class CommentServiceTest {

    @Mock
    private CommentRepository commentRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private CommentService commentService;

    @Mock
    private PostRepository postRepository;

    @Mock
    private AuthService authService;

    private UUID userId;

    @Test
    public void getComments() {

        UUID postId = UUID.randomUUID();

        when(commentRepository.findByPostId(postId)).thenReturn(List.of( new Comment()));

        List<Comment> result = commentService.getComments(postId);

        assertFalse(result.isEmpty());
    }

    @Test
    void shouldCreateComment() {

        UUID postId = UUID.randomUUID();

        CommentRequest req = new CommentRequest();
        req.setComment("hello");

        User user = new User();
        user.setId(userId);

        Post post = new Post();
        post.setId(postId);

        when(authService.getAuthenticatedUser()).thenReturn(user);

        when(postRepository.findById(postId))
                .thenReturn(Optional.of(post));

        commentService.create(postId, req);

        verify(commentRepository).save(any(Comment.class));
    }


}
