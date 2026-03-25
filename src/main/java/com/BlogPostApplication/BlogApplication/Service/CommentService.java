package com.BlogPostApplication.BlogApplication.Service;

import com.BlogPostApplication.BlogApplication.Entities.Post;
import com.BlogPostApplication.BlogApplication.Repository.CommentRepository;
import com.BlogPostApplication.BlogApplication.Repository.PostRepository;
import org.springframework.stereotype.Service;
import com.BlogPostApplication.BlogApplication.Entities.Comment;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class CommentService {
    private final CommentRepository repository;
    private final PostRepository postRepository;

    public CommentService(CommentRepository repository, PostRepository postRepository){
        this.repository=repository;
        this.postRepository = postRepository;
    }

//    public void addComment(Long postId, String name, String email, String commentText){
//        Post post = postRepository.findById(postId).orElse(null);
//        if(post != null){
//            comment.setPost(post);
//            repository.save(comment);
//        }
//    }

    public void addComment(Long postId, String name, String email, String commentText){
        Comment comment = new Comment();
        comment.setName(name);
        comment.setEmail(email);
        comment.setComment(commentText);
        comment.setCreatedAt(LocalDateTime.now());

        Post post = postRepository.findById(postId).orElseThrow();
        comment.setPost(post);
        repository.save(comment);
    }

    public void updateComment(Long id, String content){
        Comment comment = repository.findById(id).orElse(null);
        if(comment != null){
            comment.setComment(content);
            repository.save(comment);
        }
    }

//    public List<Comment> getComments(Post post){
//        return repository.findByPostAndParentCommentIsNull(post);
//    }
//
//    public Comment getCommentById(Long id){
//        return repository.findById(id).orElse(null);
//    }

    public void deleteComment(Long id){
        repository.deleteById(id);
    }

//    public void addReply(Long parentId, Comment reply){
//        Comment parent = repository.findById(parentId).orElse(null);
//
//        if (parent != null){
//            reply.setParentComment(parent);
//            reply.setPost(parent.getPost());
//            repository.save(reply);
//        }
//    }

//    public void addReply(Long parentId, Long postId, String name, String email, String commenttext) {
//        Comment reply = new Comment();
//        reply.setName(name);
//        reply.setEmail(email);
//        reply.setComment(commenttext);
//
//        Comment parent = repository.findById(parentId).orElseThrow();
//        Post post = postRepository.findById(postId).orElseThrow();
//
//        reply.setParentComment(parent);
//        reply.setPost(post);
//
//        repository.save(reply);
//    }
}
