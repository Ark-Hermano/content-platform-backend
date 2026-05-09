package com.content.platform.services;

import com.content.platform.dtos.CommentRequest;
import com.content.platform.entity.Comment;
import com.content.platform.entity.Post;
import com.content.platform.entity.User;
import com.content.platform.repository.CommentRepository;
import com.content.platform.repository.PostRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import lombok.RequiredArgsConstructor;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class CommentService {

    private final CommentRepository commentRepository;

    private final PostRepository postRepository;

    private final AuthService authService;

    public List<Comment> getComments(UUID postId) {

        List<Comment> postComments = commentRepository.findByPostId(postId);

        return postComments;
    }

    @Transactional
    public void create(UUID postId, CommentRequest req) {

        if (req.getComment() == null || req.getComment().isBlank()) {
            throw new RuntimeException("Comment cannot be empty");
        }

        User user = authService.getAuthenticatedUser();

        Post post = postRepository.findById(postId)
                .orElseThrow(() -> new RuntimeException("Post not found"));

        Comment comment = new Comment();
        comment.setPost(post);
        comment.setUser(user);
        comment.setComment(req.getComment());

        commentRepository.save(comment);
    }

    @Transactional
    public void deleteComment(UUID id) {

        User user = authService.getAuthenticatedUser();

        Comment comment = commentRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Comment not found"));

        if (!comment.getUser().getId().equals(user.getId())) {
            throw new RuntimeException("You cannot delete this comment");
        }

        commentRepository.delete(comment);
    }
}
