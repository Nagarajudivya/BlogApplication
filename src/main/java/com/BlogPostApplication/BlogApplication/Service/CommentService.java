package com.BlogPostApplication.BlogApplication.Service;

import com.BlogPostApplication.BlogApplication.Repository.CommentRepository;
import org.springframework.stereotype.Service;
import com.BlogPostApplication.BlogApplication.Entities.Comment;
import java.util.List;

@Service
public class CommentService {
    private final CommentRepository repository;

    public CommentService(CommentRepository repository){
        this.repository=repository;
    }

    public List<Comment> getComments(){
        return repository.findAll();
    }

    public Comment saveComment(Comment comment){
        return repository.save(comment);
    }

    public void deleteComment(int id){
        repository.deleteById(id);
    }
}
