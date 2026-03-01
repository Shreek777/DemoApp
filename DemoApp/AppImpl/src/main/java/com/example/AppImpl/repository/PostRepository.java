package com.example.AppImpl.repository;

import com.example.AppImpl.enity.Post;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PostRepository extends JpaRepository<Post, Long> {


    @Query(value = "SELECT * FROM posts WHERE status = 'ACTIVE' ORDER BY created_at DESC", nativeQuery = true)
    List<Post> findAllActivePosts();

    @Query(value = "SELECT * FROM posts WHERE user_id = :userId AND status = 'ACTIVE' ORDER BY created_at DESC", nativeQuery = true)
    List<Post> findAllByUserId(@Param("userId") Long userId);

    @Query(value = "SELECT * FROM posts WHERE platform = :platform AND status = 'ACTIVE' ORDER BY created_at DESC", nativeQuery = true)
    List<Post> findAllByPlatform(@Param("platform") String platform);

    @Query(value = "SELECT COUNT(*) FROM likes WHERE post_id = :postId", nativeQuery = true)
    int countLikesByPostId(@Param("postId") Long postId);

    @Query(value = "SELECT COUNT(*) FROM comments WHERE post_id = :postId", nativeQuery = true)
    int countCommentsByPostId(@Param("postId") Long postId);
}
