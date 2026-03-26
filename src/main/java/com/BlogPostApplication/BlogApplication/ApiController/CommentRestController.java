package com.BlogPostApplication.BlogApplication.ApiController;

import com.BlogPostApplication.BlogApplication.Entities.Comment;
import com.BlogPostApplication.BlogApplication.Entities.Post;
import com.BlogPostApplication.BlogApplication.Entities.User;
import com.BlogPostApplication.BlogApplication.Repository.UserRepository;
import com.BlogPostApplication.BlogApplication.Service.CommentService;
import com.BlogPostApplication.BlogApplication.Service.PostService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;
import java.security.Principal;
import java.util.List;

@RestController
@RequestMapping("/api/comments")
public class CommentRestController {

    @Autowired
    private CommentService commentService;

    @Autowired
    private PostService postService;

    @Autowired
    private UserRepository userRepository;


    @PostMapping
    public ResponseEntity<?> addComment(@RequestParam Long postId,
                                        @RequestParam String name,
                                        @RequestParam String email,
                                        @RequestParam String comment) {
        Post post = postService.getPostById(postId);
        if (post == null) {
            return ResponseEntity.status(404).body("{\"error\":\"Post not found\"}");
        }

        commentService.addComment(postId, name, email, comment);
        return ResponseEntity.status(201).body("{\"message\":\"Comment added successfully\"}");
    }


    @GetMapping("/post/{postId}")
    public ResponseEntity<?> getCommentsByPost(@PathVariable Long postId) {
        Post post = postService.getPostById(postId);
        if (post == null) {
            return ResponseEntity.status(404).body("{\"error\":\"Post not found\"}");
        }

        List<Comment> comments = commentService.getCommentsByPostId(postId);
        return ResponseEntity.ok(comments);
    }


    @PutMapping("/{id}")
    public ResponseEntity<?> updateComment(@PathVariable Long id,
                                           @RequestParam String comment,
                                           @RequestParam Long postId,
                                           @AuthenticationPrincipal UserDetails userDetails) {

        if (!canManageComment(postId, id, userDetails)) {
            return ResponseEntity.status(403).body("{\"error\":\"Access denied\"}");
        }

        Comment existingComment = commentService.getCommentById(id);
        if (existingComment == null) {
            return ResponseEntity.status(404).body("{\"error\":\"Comment not found\"}");
        }

        commentService.updateComment(id, comment);
        return ResponseEntity.ok("{\"message\":\"Comment updated successfully\"}");
    }


    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteComment(@PathVariable Long id,
                                           @RequestParam Long postId,
                                           @AuthenticationPrincipal UserDetails userDetails){

        System.out.println("prinicpe "+ userDetails.getUsername());

        System.out.println("psot id:: "+ postId+ id);

        if (!canManageComment(postId, id, userDetails)) {
            return ResponseEntity.status(403).body("{\"error\":\"Access denied\"}");
        }

        Comment existingComment = commentService.getCommentById(id);
        if (existingComment == null) {
            return ResponseEntity.status(404).body("{\"error\":\"Comment not found\"}");
        }

        commentService.deleteComment(id);
        return ResponseEntity.ok("{\"message\":\"Comment deleted successfully\"}");
    }


//    private boolean canManageComment(Long postId, Long CommentId, Principal principal) {
//        if (principal == null) return false;
//
//        Post post = postService.getPostById(postId);
//        if (post == null) return false;
//
//        User user = userRepository.findByEmail(principal.getName());
//        if (user == null) return false;
//
//        // Admin can manage all comments
//        if ("ROLE_ADMIN".equals(user.getRole())) return true;
//
//        Post post1 = postService.getPostById(postId);
//        if (post1 != null && post.getAuthorId() != null
//                && post.getAuthorId().equals(user.getId())) {
//            return true;
//        }
//
//        Comment comment = commentService.getCommentById(commentId);
//        if (comment != null && user.getEmail() != null
//                && user.getEmail().equals(comment.getEmail())) {
//            return true;
//        }
//
//        return false;
//
//        // Author of the post can manage comments
////        if (post.getAuthorId() == null) return false;
////
////        return post.getAuthorId().equals(user.getId());
//    }


    private boolean canManageComment(Long postId, Long commentId,  UserDetails userDetails) {
        if (userDetails == null) return false;

        Post post = postService.getPostById(postId);
        if (post == null) return false;

        System.out.println("principle name: "+userDetails.getUsername());

        User user = userRepository.findByEmail(userDetails.getUsername());
        if (user == null) return false;

        // 1. Admin can manage all comments
        if ("ROLE_ADMIN".equals(user.getRole())) return true;

        // 2. Post author can manage comments on their post
        if (post.getAuthorId() != null && post.getAuthorId().equals(user.getId())) {
            return true;
        }

        // 3. Comment owner can manage their own comment
        Comment comment = commentService.getCommentById(commentId);
        if (comment != null && user.getEmail() != null
                && user.getEmail().equals(comment.getEmail())) {
            return true;
        }

        return false;
    }
}