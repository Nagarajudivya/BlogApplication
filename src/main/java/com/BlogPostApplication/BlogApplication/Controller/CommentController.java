package com.BlogPostApplication.BlogApplication.Controller;

import com.BlogPostApplication.BlogApplication.Entities.Comment;
import com.BlogPostApplication.BlogApplication.Service.CommentService;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class CommentController {
    private final CommentService service;

    public CommentController(CommentService service){
        this.service = service;
    }

    @PostMapping("/addComment")
    public String addComment(@RequestParam Long postId, @RequestParam String name,
                             @RequestParam String email, @RequestParam String comment){
        service.addComment(postId, name, email, comment);
        return "redirect:/post/" + postId;
    }

    @PostMapping("/updateComment")
    public String updateComment(@RequestParam Long id, @RequestParam String comment, @RequestParam Long postId){
        service.updateComment(id, comment);
        return "redirect:/post/" + postId;
    }

    @GetMapping("/deleteComment")
    public String deleteComment(@RequestParam Long commentId, @RequestParam Long postId){
        service.deleteComment(commentId);
        return "redirect:/post/" + postId;
    }

//    @PostMapping("/replyComment")
//    public String addReply(@RequestParam Long parentId, @RequestParam Long postId,
//                           @RequestParam String name, @RequestParam String email,
//                           @RequestParam String comment){
//        service.addReply(parentId, postId, name, email, comment);
//        return "redirect:/post/" + postId;
//    }
}
