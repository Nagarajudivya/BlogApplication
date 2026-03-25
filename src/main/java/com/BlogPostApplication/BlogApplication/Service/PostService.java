package com.BlogPostApplication.BlogApplication.Service;

import com.BlogPostApplication.BlogApplication.Entities.User;
import com.BlogPostApplication.BlogApplication.Repository.PostRepository;
import com.BlogPostApplication.BlogApplication.Entities.Post;
import com.BlogPostApplication.BlogApplication.Entities.Tag;
import com.BlogPostApplication.BlogApplication.Repository.TagRepository;
import com.BlogPostApplication.BlogApplication.Repository.UserRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.data.domain.Pageable;

import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.ArrayList;

import java.util.List;

@Service
public class PostService {
    private final PostRepository repository;
    private final TagRepository tagRepository;
    private final UserRepository userRepository;

    public PostService(PostRepository repository, TagRepository tagRepository, UserRepository userRepository){
        this.repository=repository;
        this.tagRepository = tagRepository;
        this.userRepository = userRepository;
    }

    public List<Post> getAllPosts(){
        return repository.findAll();
    }

    public Post getPostById(Long id){
        return repository.findById(id).orElse(null);
    }

//    public Post savePost(Post post, List<Long> tagIds){
//        if(tagIds != null){
//            List<Tag> tags = tagRepository.findAllById(tagIds);
//            post.setTags(tags);
//        }
//        return repository.save(post);
//    }

    public Post savePost(Post post, String tags, String userEmail){
        if(userEmail != null){
            User user = userRepository.findByEmail(userEmail);
            if (user != null){
                post.setAuthorId(user.getId());
                if (user.getRole().equals("ROLE_AUTHOR")){
                    post.setAuthor(user.getName());
                }
            }
        }

        if(post.getPublishedAt() == null){
            post.setPublishedAt(LocalDateTime.now());
        }

        List<Tag> tagList = new ArrayList<>();
        if(tags != null && !tags.isEmpty()){
            String[] tagArray = tags.split(",");
            for(String tagName : tagArray){
                tagName = tagName.trim();

                Tag existingTag = tagRepository.findByName(tagName);

                if(existingTag != null){
                    tagList.add(existingTag);
                }else{
                    Tag tag = new Tag();
                    tag.setName(tagName);
                    tagRepository.save(tag);
                    tagList.add(tag);
                }
            }
        }
        post.setTags(tagList);

        return repository.save(post);
    }

    public boolean deletePost(Long id, String userEmail) {
        Post post = repository.findById(id).orElse(null);
        if (post == null) return false;

        User user = userRepository.findByEmail(userEmail);
        if (user == null) return false;

        if (user.getRole().equals("ROLE_ADMIN")) {
            repository.deleteById(id);
            return true;
        }

        if (post.getAuthorId() == null){
            repository.deleteById(id);
            return true;
        }

        if (post.getAuthorId().equals(user.getId())){
            repository.deleteById(id);
            return true;
        }
        return false;
    }

    public boolean canEditPost(Long postId, String userEmail) {
        Post post = repository.findById(postId).orElse(null);
        if (post == null) return false;

        User user = userRepository.findByEmail(userEmail);
        if (user == null) return false;

        if (user.getRole().equals("ROLE_ADMIN")) return true;

        if (post.getAuthorId() == null) return true;

        return post.getAuthorId().equals(user.getId());

//        return post.getAuthorId() != null && post.getAuthorId().equals(user.getId());
    }

    public List<Tag> getAllTags(){
        return tagRepository.findAll();
    }

    public Page<Post> getPaginatedposts(int start, int limit, String sortField, String order){
        Sort sort = "asc".equalsIgnoreCase(order)
                ? Sort.by(sortField).ascending()
                : Sort.by(sortField).descending();
        int pageNo = (start - 1) / limit;
        Pageable pageable = PageRequest.of(pageNo, limit, sort);
        return repository.findAll(pageable);
    }

//    public List<Post> searchPosts(String keyword, String author, String tagName, String sort){
//        if(keyword == null && keyword.trim().isEmpty()){
//            return repository.findAll();
//        }
//        Sort sorting = sort != null &&sort.equals("asc")
//                ? Sort.by("publishedAt").ascending()
//                : Sort.by("publishedAt").descending();
////        String sortOrder = (sort != null && sort.equals("asc")) ? "asc" : "desc";
//        return repository.searchPosts(keyword.trim(), sorting);
//    }

//    public List<Post> searchPosts(String keyword, String author, String tagName, String sort) {
//        String kw   = (keyword != null && !keyword.trim().isEmpty()) ? keyword.trim() : null;
//        String auth = (author != null && !author.trim().isEmpty()) ? author.trim().toLowerCase() : null;
//        String tag  = (tagName != null && !tagName.trim().isEmpty()) ? tagName.trim().toLowerCase() : null;
//
//        Sort sorting = "asc".equals(sort)
//                ? Sort.by("publishedAt").ascending()
//                : Sort.by("publishedAt").descending();
//
//        return repository.searchPosts(kw, auth, tag, sorting);
//    }

    public List<Post> searchPosts(String search, String sortField, String order, String author, String tagName) {
        String kw = (search != null && !search.trim().isEmpty())
                ? search.trim() : null;
        String auth = (author != null && !author.trim().isEmpty()) ?author.trim() : null;
        String tag = (tagName != null && !tagName.trim().isEmpty()) ? tagName.trim().toLowerCase() : null;
        Sort sort = "asc".equalsIgnoreCase(order)
                ? Sort.by(sortField != null ? sortField : "publishedAt").ascending()
                : Sort.by(sortField != null ? sortField : "publishedAt").descending();
        return repository.searchPosts(kw, auth, tag, sort);
    }

    public List<String> getAllAuthors() {
        return repository.findDistinctAuthors();
    }
}

