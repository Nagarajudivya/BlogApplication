package com.BlogPostApplication.BlogApplication.Repository;

import com.BlogPostApplication.BlogApplication.Entities.Post;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PostRepository extends JpaRepository<Post, Long> {
}
