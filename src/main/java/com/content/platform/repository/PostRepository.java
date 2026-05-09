package com.content.platform.repository;

import com.content.platform.entity.Post;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.domain.Pageable;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public interface PostRepository extends JpaRepository<Post, UUID> {

    List<Post> findAllByOrderByCreatedAtDesc(Pageable pageable);

    List<Post> findByCreatedAtLessThanOrderByCreatedAtDesc(
            LocalDateTime cursor,
            Pageable pageable
    );

    @EntityGraph(attributePaths = {"medias"})
    @Query("SELECT p FROM Post p LEFT JOIN FETCH p.medias WHERE p.user.id = :userId")
    List<Post> findByUserId(UUID userId);

    @Query("SELECT p FROM Post p LEFT JOIN FETCH p.medias LEFT JOIN FETCH p.user ORDER BY p.createdAt DESC")
    List<Post> getRecentPosts();
}
