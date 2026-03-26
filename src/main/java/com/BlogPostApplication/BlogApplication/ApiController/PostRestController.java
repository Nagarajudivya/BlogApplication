package com.BlogPostApplication.BlogApplication.ApiController;

import com.BlogPostApplication.BlogApplication.Entities.Post;
import com.BlogPostApplication.BlogApplication.Service.PostService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.security.Principal;
import java.util.List;

@RestController
@RequestMapping("/api/posts")
public class PostRestController {

    @Autowired
    private PostService postService;

    @GetMapping()
    public ResponseEntity<?> getAllPosts(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "4") int size,
            @RequestParam(defaultValue = "publishedAt") String sortField,
            @RequestParam(defaultValue = "desc") String order) {

        Page<Post> posts = postService.getPaginatedposts(page, size, sortField, order);
         return ResponseEntity.ok(posts);
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getPostById(@PathVariable Long id) {
        System.out.println("Here in get post");

        Post post = postService.getPostById(id);

        if (post == null) {
            return ResponseEntity.status(404).body("Post not found");
        }
        return ResponseEntity.ok(post);
    }


    @PostMapping("/save")
    public ResponseEntity<?> createPost(@RequestBody Post post,
                                        @RequestParam(required = false) String tagNames,
                                        @RequestParam(required = false) String email,
                                        Principal principal) {

        if (principal == null) {
            return ResponseEntity.status(401).body("Unauthorized");
        }

        postService.savePost(post, tagNames, principal.getName());

        return ResponseEntity.status(201).body("Post created successfully");
    }


    @PutMapping("/{id}")
    public ResponseEntity<?> updatePost(@PathVariable Long id,
                                        @RequestBody Post post,
                                        @RequestParam(required = false) String tagNames,
                                        Principal principal) {

        if (principal == null) {
            return ResponseEntity.status(401).body("Unauthorized");
        }

        if (!postService.canEditPost(id, principal.getName())) {
            return ResponseEntity.status(403).body("Access denied");
        }

        Post existingPost = postService.getPostById(id);

        if (existingPost == null) {
            return ResponseEntity.status(404).body("Post not found");
        }

        existingPost.setTitle(post.getTitle());
        existingPost.setExcerpt(post.getExcerpt());
        existingPost.setContent(post.getContent());

        postService.savePost(existingPost, tagNames, principal.getName());

        return ResponseEntity.ok("Post updated successfully");
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deletePost(@PathVariable Long id, Principal principal) {

        if (principal == null) {
            return ResponseEntity.status(401).body("Unauthorized");
        }

        Post post = postService.getPostById(id);

        if (post == null) {
            return ResponseEntity.status(404).body("Post not found");
        }

        postService.deletePost(id, principal.getName());

        return ResponseEntity.ok("Post deleted successfully");
    }

    @GetMapping("/search")
    public ResponseEntity<List<Post>> searchPosts(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) String author,
            @RequestParam(required = false) String tagName,
            @RequestParam(defaultValue = "publishedAt") String sortField,
            @RequestParam(defaultValue = "desc") String order) {

        List<Post> posts = postService.searchPosts(search, sortField, order, author, tagName);
        return ResponseEntity.ok(posts);
    }
}