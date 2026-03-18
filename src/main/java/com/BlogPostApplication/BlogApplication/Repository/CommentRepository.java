package com.BlogPostApplication.BlogApplication.Repository;

import com.BlogPostApplication.BlogApplication.Entities.Comment;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CommentRepository extends JpaRepository<Comment, Integer> {
}
