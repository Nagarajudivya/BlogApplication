package com.BlogPostApplication.BlogApplication.Controller;

import com.BlogPostApplication.BlogApplication.Service.PostService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import com.BlogPostApplication.BlogApplication.Entities.Post;
import org.springframework.data.domain.Page;

import java.util.List;

@Controller
public class PostController {
    private final PostService service;

    public PostController(PostService service){
        this.service = service;
    }

    @GetMapping("/")
    public String Posts(Model model, @RequestParam(value = "page", defaultValue = "0") int page,
                        @RequestParam(value = "keyword", required = false) String keyword){
        int pageSize = 2;

        if(keyword != null && !keyword.isEmpty()){
            List<Post> posts = service.searchPosts(keyword);

            model.addAttribute("posts", posts);
            model.addAttribute("currentPage", 0);
            model.addAttribute("totalPages", 0);
        } else {
            Page<Post> postPage = service.getPaginatedposts(page, pageSize);

            model.addAttribute("posts", postPage.getContent());
            model.addAttribute("currentPage", page);
            model.addAttribute("totalPages", postPage.getTotalPages());
        }

//        model.addAttribute("posts", service.getAllPosts());
        model.addAttribute("keyword", keyword);
        return "posts";
    }

    @GetMapping("post/{id}")
    public String ViewPost(@PathVariable Long id, Model model){
        model.addAttribute("post", service.getPostById(id));
        return "post";
    }

    @GetMapping("/create")
    public String create(Model model){
        model.addAttribute("post", new Post());
        model.addAttribute("tags", service.getAllTags());
        return "createPost";
    }

    @PostMapping("/save")
    public String save(@ModelAttribute Post post, @RequestParam(value = "tagNames",
            required = false) String tagNames){
        service.savePost(post, tagNames);
        return "redirect:/";
    }

    @GetMapping("edit/{id}")
    public String editPost(@PathVariable Long id, Model model){
        model.addAttribute("post", service.getPostById(id));
        model.addAttribute("tags", service.getAllTags());
        return "editPost";
    }

//    @PostMapping("/update")
//    public String updatePost(@ModelAttribute Post post, @RequestParam("tagIds") String tags){
//        service.savePost(post, tags);
//        return "redirect:/";
//    }

    @PostMapping("/update")
    public String updatePost(@ModelAttribute Post post,
                             @RequestParam(value = "tagNames", required = false) String tagNames){

        service.savePost(post, tagNames);
        return "redirect:/";
    }

    @GetMapping("delete/{id}")
    public String deletePost(@PathVariable Long id){
        service.deletePost(id);
        return "redirect:/";
    }

}
