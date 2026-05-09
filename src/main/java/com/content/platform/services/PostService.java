package com.content.platform.services;


import com.content.platform.dtos.FeedResponse;
import com.content.platform.dtos.PostResponse;
import com.content.platform.entity.Media;
import com.content.platform.entity.Post;
import com.content.platform.entity.User;
import com.content.platform.repository.MediaRepository;
import com.content.platform.repository.PostRepository;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import lombok.RequiredArgsConstructor;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class PostService {

    private final PostRepository postRepository;

    private final MediaRepository mediaRepository;

    private final StorageService storageService;

    private final AuthService authService;

    public FeedResponse feed(LocalDateTime cursor, int limit) {

        List<Post> posts;

        if (cursor == null) {
            posts = postRepository.findAllByOrderByCreatedAtDesc(
                    PageRequest.of(0, limit)
            );
        } else {
            posts = postRepository.findByCreatedAtLessThanOrderByCreatedAtDesc(
                    cursor,
                    PageRequest.of(0, limit)
            );
        }

        List<PostResponse> data = posts.stream()
                .map(this::toResponse)
                .toList();

        LocalDateTime nextCursor = posts.isEmpty()
                ? null
                : posts.get(posts.size() - 1).getCreatedAt();

        return new FeedResponse(data, nextCursor);
    }

    private PostResponse toResponse(Post post) {
        return new PostResponse(
                post.getId(),
                post.getDescription(),
                post.getCreatedAt(),
                post.getUser() != null ? post.getUser().getId() : null,
                post.getMedias().stream()
                        .map(Media::getId)
                        .toList()
        );
    }

    public List<PostResponse> listById() {

        User user = authService.getAuthenticatedUser();

        return postRepository.findByUserId(user.getId())
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional
    public void deletePost(UUID id) {

        List<Media> medias = mediaRepository.findByPostId(id);

        for (Media media : medias) {

            try {
                storageService.delete(media.getFilename());
            } catch (IOException e) {
                throw new RuntimeException("Error deleting media file", e);
            }
        }

        mediaRepository.deleteAll(medias);

        postRepository.deleteById(id);

    }

    @Transactional
    public UUID upload(MultipartFile file) {

        validateFile(file);

        try {

            String filename = storageService.save(file);

            User user = authService.getAuthenticatedUser();

            Post post = createPostForUser(user);

            Media media = createAndSaveMedia(file, filename, post);

            return media.getId();

        } catch (IOException e) {
            throw new RuntimeException("Error saving file", e);
        }

    }


    private Post createPostForUser(User user) {

        Post post = new Post();
        post.setUser(user);

        return postRepository.save(post);
    }

    private Media createAndSaveMedia(MultipartFile file, String filename, Post post) {

        Media media = new Media();
        media.setFilename(filename);
        media.setOriginalName(file.getOriginalFilename());
        media.setContentType(file.getContentType());
        media.setSize(file.getSize());
        media.setPost(post);

        return mediaRepository.save(media);
    }

    private void validateFile(MultipartFile file) {

        if (file == null || file.isEmpty()) {
            throw new RuntimeException("File is empty");
        }

        String contentType = file.getContentType();

        if (contentType == null || !contentType.startsWith("image/")) {
            throw new RuntimeException("Only images allowed");
        }

        if (file.getSize() > 5_000_000) {
            throw new RuntimeException("File too large (max 5MB)");
        }
    }
}
