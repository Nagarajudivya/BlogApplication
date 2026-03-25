package com.BlogPostApplication.BlogApplication.Controller;

import com.BlogPostApplication.BlogApplication.Entities.Comment;
import com.BlogPostApplication.BlogApplication.Repository.UserRepository;
import com.BlogPostApplication.BlogApplication.Service.CommentService;
import com.BlogPostApplication.BlogApplication.Service.PostService;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import com.BlogPostApplication.BlogApplication.Entities.Post;
import com.BlogPostApplication.BlogApplication.Entities.User;

import java.security.Principal;

@Controller
public class CommentController {
    private final CommentService service;
    private final PostService postService;
    private final UserRepository userRepository;

    public CommentController(CommentService service, PostService postService, UserRepository userRepository){
        this.service = service;
        this.postService = postService;
        this.userRepository = userRepository;
    }

    @PostMapping("/addComment")
    public String addComment(@RequestParam Long postId, @RequestParam String name,
                             @RequestParam String email, @RequestParam String comment){
        service.addComment(postId, name, email, comment);
        return "redirect:/post/" + postId;
    }

    @PostMapping("/updateComment")
    public String updateComment(@RequestParam Long id, @RequestParam String comment, @RequestParam Long postId,
                                Principal principal){
        if (canManageComment(postId, principal)){
            service.updateComment(id, comment);
        }
        return "redirect:/post/" + postId;
    }

    @GetMapping("/deleteComment")
    public String deleteComment(@RequestParam Long commentId, @RequestParam Long postId, Principal principal){
        if(canManageComment(postId, principal)){
            service.deleteComment(commentId);
        }
        return "redirect:/post/" + postId;
    }

    private boolean canManageComment(Long postId, Principal principal) {
        if (principal == null) return false;

        Post post = postService.getPostById(postId);
        if (post == null) return false;

        User user = userRepository.findByEmail(principal.getName());
        if (user == null) return false;

        if (user.getRole().equals("ROLE_ADMIN")) return true;

        if (post.getAuthorId() == null) return false;
        return post.getAuthorId().equals(user.getId());
    }

//    @PostMapping("/replyComment")
//    public String addReply(@RequestParam Long parentId, @RequestParam Long postId,
//                           @RequestParam String name, @RequestParam String email,
//                           @RequestParam String comment){
//        service.addReply(parentId, postId, name, email, comment);
//        return "redirect:/post/" + postId;
//    }
}
