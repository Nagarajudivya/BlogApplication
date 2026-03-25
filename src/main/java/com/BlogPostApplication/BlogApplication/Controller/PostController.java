package com.BlogPostApplication.BlogApplication.Controller;

import com.BlogPostApplication.BlogApplication.Entities.Tag;
import com.BlogPostApplication.BlogApplication.Entities.User;
import com.BlogPostApplication.BlogApplication.Repository.UserRepository;
import com.BlogPostApplication.BlogApplication.Service.PostService;
import com.BlogPostApplication.BlogApplication.Service.UserService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import com.BlogPostApplication.BlogApplication.Entities.Post;
import org.springframework.data.domain.Page;

import java.security.Principal;
import java.util.List;

@Controller
public class PostController {
    private final PostService service;
    private final UserRepository userRepository;

    public PostController(PostService service, UserRepository userRepository){
        this.service = service;
        this.userRepository = userRepository;
    }

//    @GetMapping("/")
//    public String Posts(Model model, @RequestParam(value = "page", defaultValue = "0") int page,
//                        @RequestParam(value = "keyword", required = false) String keyword,
//                        @RequestParam(value = "sort", defaultValue = "desc") String sort){
//        int pageSize = 2;
//
//        if(keyword != null && !keyword.isEmpty()){
//            List<Post> posts = service.searchPosts(keyword, sort);
//
//            model.addAttribute("posts", posts);
//            model.addAttribute("currentPage", 0);
//            model.addAttribute("totalPages", 0);
//        } else {
//            Page<Post> postPage = service.getPaginatedposts(page, pageSize, sort);
//
//            model.addAttribute("posts", postPage.getContent());
//            model.addAttribute("currentPage", page);
//            model.addAttribute("totalPages", postPage.getTotalPages());
//        }
//
////        model.addAttribute("posts", service.getAllPosts());
//        model.addAttribute("keyword", keyword);
//        model.addAttribute("sort", sort);
//        return "posts";
//    }


    @GetMapping("/")
    public String Posts(Model model,
                        @RequestParam(value = "start", defaultValue = "1") int start,
                        @RequestParam(value = "limit", defaultValue = "4") int limit,
                        @RequestParam(value = "search", required = false) String search,
                        @RequestParam(value = "author", required = false) String author,
                        @RequestParam(value = "tagName", required = false) String tagName,
                        @RequestParam(value = "sortField", defaultValue = "publishedAt") String sortField,
                        @RequestParam(value = "order", defaultValue = "desc") String order) {
//        int pageSize = 4;

        boolean hasFilters = (search != null && !search.isEmpty())
                || (author != null && !author.isEmpty())
                || (tagName != null && !tagName.isEmpty());

        if (hasFilters) {
            List<Post> posts = service.searchPosts(search, sortField, order, author, tagName);
            model.addAttribute("posts", posts);
            model.addAttribute("totalpages", 0);
            model.addAttribute("start", 1);
        } else {
            Page<Post> postPage = service.getPaginatedposts(start, limit, sortField, order);
            model.addAttribute("posts", postPage.getContent());
            model.addAttribute("totalPages", postPage.getTotalPages());
            model.addAttribute("start", start);
        }
        model.addAttribute("allAuthors", service.getAllAuthors());
        model.addAttribute("allTags", service.getAllTags());
        model.addAttribute("search", search);
        model.addAttribute("author", author);
        model.addAttribute("tagName", tagName);
        model.addAttribute("sortField", sortField);
        model.addAttribute("order", order);
        model.addAttribute("limit", limit);
        return "posts";
    }

    @GetMapping("post/{id}")
    public String ViewPost(@PathVariable Long id, Model model){
        model.addAttribute("post", service.getPostById(id));
        return "post";
    }

    @GetMapping("/create")
    public String create(Model model, Principal principal){
        Post post = new Post();
        boolean isAdmin = false;
        if (principal != null){
            User user = userRepository.findByEmail(principal.getName());
            isAdmin = user.getRole().equals("ROLE_ADMIN");
            if (!isAdmin){
                post.setAuthor(user.getName());
            }
        }
        model.addAttribute("post", post);
        model.addAttribute("tags", service.getAllTags());
        model.addAttribute("isAdmin", isAdmin);
        return "createPost";
    }

    @PostMapping("/save")
    public String save(@ModelAttribute Post post, @RequestParam(value = "tagNames",
            required = false) String tagNames, Principal principal){
        service.savePost(post, tagNames, principal != null ? principal.getName() : null);
        return "redirect:/";
    }

    @GetMapping("/edit/{id}")
    public String editPost(@PathVariable Long id, Model model, Principal principal){
        if(principal == null){
            return "redirect:/login";
        }
        if (!service.canEditPost(id, principal.getName())){
            return "redirect:/";
        }
        Post post = service.getPostById(id);

        String tagString = "";
        if(post.getTags() != null ){
            tagString = post.getTags().stream().map(Tag::getName).
                    reduce((a, b) -> a + "," +b).orElse("");
        }
        model.addAttribute("post", post);
        model.addAttribute("tagString", tagString);
        return "editPost";
    }

    @PostMapping("/update")
    public String updatePost(@ModelAttribute Post post,
                             @RequestParam(value = "tagNames", required = false) String tagNames,
                             Principal principal){
        if(principal == null){
            return "redirect:/login";
        }
        if (!service.canEditPost(post.getId(), principal.getName())){
            return "redirect:/";
        }

        Post existingPost = service.getPostById(post.getId());

        existingPost.setTitle(post.getTitle());
        existingPost.setExcerpt(post.getExcerpt());
        existingPost.setContent(post.getContent());

        service.savePost(existingPost, tagNames, principal.getName());
        return "redirect:/";
    }

    @GetMapping("/delete/{id}")
    public String deletePost(@PathVariable Long id, Principal principal){
        if (principal == null){
            return "redirect:/login";
        }
        service.deletePost(id, principal.getName());
        return "redirect:/";
    }

}
