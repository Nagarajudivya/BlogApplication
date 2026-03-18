package com.BlogPostApplication.BlogApplication.Repository;

import com.BlogPostApplication.BlogApplication.Entities.Comment;
import com.BlogPostApplication.BlogApplication.Entities.Post;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CommentRepository extends JpaRepository<Comment, Long> {
    List<Comment> findByPostAndParentCommentIsNull(Post post);

//    List<Comment> findByParentComment(Comment parentComment);
}
