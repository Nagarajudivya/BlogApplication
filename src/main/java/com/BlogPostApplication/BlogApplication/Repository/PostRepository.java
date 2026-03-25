package com.BlogPostApplication.BlogApplication.Repository;

import com.BlogPostApplication.BlogApplication.Entities.Post;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PostRepository extends JpaRepository<Post, Long> {

    @Query("SELECT DISTINCT p FROM Post p LEFT JOIN p.tags t WHERE " +
            "(COALESCE(:keyword, '') = '' OR " +
            "LOWER(p.title) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
            "LOWER(p.content) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
            "LOWER(p.author) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
            "LOWER(p.excerpt) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
            "LOWER(t.name) LIKE LOWER(CONCAT('%', :keyword, '%'))) " +

            "AND (COALESCE(:author, '') = '' OR LOWER(p.author) = :author) " +
            "AND (COALESCE(:tagName, '') = '' OR LOWER(t.name) = :tagName)"
    )
    List<Post> searchPosts(@Param("keyword") String keyword,
                           @Param("author") String author,
                           @Param("tagName") String tagName,
                           Sort sort);

    @Query("SELECT DISTINCT p.author FROM Post p WHERE p.author IS NOT NULL")
    List<String> findDistinctAuthors();

//    List<Post> findByAuthorId(Long authorId);
}
