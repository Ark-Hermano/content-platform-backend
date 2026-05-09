package com.content.platform.test;

import com.content.platform.dtos.FeedResponse;
import com.content.platform.dtos.PostResponse;
import com.content.platform.entity.Media;
import com.content.platform.entity.Post;
import com.content.platform.entity.User;
import com.content.platform.repository.MediaRepository;
import com.content.platform.repository.PostRepository;
import com.content.platform.repository.UserRepository;
import com.content.platform.services.AuthService;
import com.content.platform.services.PostService;

import com.content.platform.services.StorageService;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockMultipartFile;

import java.io.IOException;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;


@ExtendWith(MockitoExtension.class)
class PostServiceTest {

    @Mock
    private PostRepository postRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private MediaRepository mediaRepository;

    @InjectMocks
    private PostService postService;

    @Mock
    private StorageService storageService;

    @Mock
    private AuthService authService;

    private UUID userId;

    @Test
    void shouldUploadImageSuccessfully() {

        MockMultipartFile file = new MockMultipartFile(
                "file",
                "image.png",
                "image/png",
                "fake-image-content".getBytes()
        );

        User user = new User();
        user.setId(userId);

        when(authService.getAuthenticatedUser()).thenReturn(user);

        when(postRepository.save(any(Post.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        when(mediaRepository.save(any(Media.class)))
                .thenAnswer(invocation -> {
                    Media media = invocation.getArgument(0);
                    media.setId(UUID.randomUUID());
                    return media;
                });

        UUID result = postService.upload(file);

        assertNotNull(result);
        verify(postRepository).save(any(Post.class));
        verify(mediaRepository).save(any(Media.class));
    }

    @Test
    void shouldListPostsByUser() {

        User user = new User();
        user.setId(userId);

        when(authService.getAuthenticatedUser()).thenReturn(user);

        when(postRepository.findByUserId(userId))
                .thenReturn(List.of(new Post()));

        List<PostResponse> result = postService.listById();

        assertFalse(result.isEmpty());
    }

    @Test
    void shouldDeletePostAndMedia() throws Exception {
        UUID postId = UUID.randomUUID();

        Media media1 = new Media();
        media1.setFilename("file1.png");

        Media media2 = new Media();
        media2.setFilename("file2.png");

        List<Media> medias = List.of(media1, media2);

        when(mediaRepository.findByPostId(postId)).thenReturn(medias);

        // storage não lança exceção
        doNothing().when(storageService).delete(anyString());

        postService.deletePost(postId);

        verify(storageService).delete("file1.png");
        verify(storageService).delete("file2.png");

        verify(mediaRepository).deleteAll(medias);
        verify(postRepository).deleteById(postId);
    }

    @Test
    void shouldThrowWhenStorageFails() throws Exception {
        UUID postId = UUID.randomUUID();

        Media media = new Media();
        media.setFilename("file.png");

        when(mediaRepository.findByPostId(postId)).thenReturn(List.of(media));

        doThrow(new IOException("fail"))
                .when(storageService).delete("file.png");

        // when + then
        RuntimeException ex = assertThrows(RuntimeException.class,
                () -> postService.deletePost(postId));

        assertTrue(ex.getMessage().contains("Error deleting media file"));

        verify(mediaRepository, never()).deleteAll(any());
        verify(postRepository, never()).deleteById(any());
    }


    @Test
    void shouldThrowWhenUserNotFound() {

        MockMultipartFile file = new MockMultipartFile(
                "file", "image.png", "image/png", "data".getBytes());

        when(authService.getAuthenticatedUser()).thenThrow(new NoSuchElementException("User not found"));

        assertThrows(NoSuchElementException.class,
                () -> postService.upload(file));
    }


    @Test
    void shouldThrowWhenFileIsEmpty() {
        MockMultipartFile file = new MockMultipartFile(
                "file", "image.png", "image/png", new byte[0]);

        RuntimeException ex = assertThrows(RuntimeException.class,
                () -> postService.upload(file));

        assertEquals("File is empty", ex.getMessage());
    }

    @Test
    void shouldThrowWhenFileIsNotImage() {
        MockMultipartFile file = new MockMultipartFile(
                "file", "file.txt", "text/plain", "content".getBytes());

        RuntimeException ex = assertThrows(RuntimeException.class,
                () -> postService.upload(file));

        assertEquals("Only images allowed", ex.getMessage());
    }


    @Test
    void shouldThrowWhenFileTooLarge() {
        byte[] largeContent = new byte[6_000_000];

        MockMultipartFile file = new MockMultipartFile(
                "file", "image.png", "image/png", largeContent);

        RuntimeException ex = assertThrows(RuntimeException.class,
                () -> postService.upload(file));

        assertEquals("File too large (max 5MB)", ex.getMessage());
    }

    @Test
    void shouldReturnMappedPostResponses() {

        // given
        UUID id1 = UUID.randomUUID();
        UUID id2 = UUID.randomUUID();

        Post post1 = new Post();
        post1.setId(id1);

        Post post2 = new Post();
        post2.setId(id2);

        when(postRepository.findAllByOrderByCreatedAtDesc(any()))
                .thenReturn(List.of(post1, post2));

        // when
        FeedResponse result = postService.feed(null, 10);

        // then
        assertEquals(2, result.data().size());

        assertEquals(id1, result.data().get(0).id());
        assertEquals(id2, result.data().get(1).id());

        verify(postRepository).findAllByOrderByCreatedAtDesc(any());
    }


}
