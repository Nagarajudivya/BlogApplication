package com.BlogPostApplication.BlogApplication.Service;

import com.BlogPostApplication.BlogApplication.Repository.PostRepository;
import com.BlogPostApplication.BlogApplication.Entities.Post;
import com.BlogPostApplication.BlogApplication.Entities.Tag;
import com.BlogPostApplication.BlogApplication.Repository.TagRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.data.domain.Pageable;
import java.util.Comparator;
import java.util.ArrayList;

import java.util.List;

@Service
public class PostService {
    private final PostRepository repository;
    private final TagRepository tagRepository;

    public PostService(PostRepository repository, TagRepository tagRepository){
        this.repository=repository;
        this.tagRepository = tagRepository;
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

    public Post savePost(Post post, String tags){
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

    public void deletePost(Long id){
        repository.deleteById(id);
    }

    public List<Tag> getAllTags(){
        return tagRepository.findAll();
    }

    public Page<Post> getPaginatedposts(int pageNo, int pageSize, String sort){
        Sort sorting = sort != null && sort.equals("asc")
                ? Sort.by("publishedAt").ascending()
                : Sort.by("publishedAt").descending();
        Pageable pageable = PageRequest.of(pageNo, pageSize, sorting);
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

    public List<Post> searchPosts(String keyword, String author, String tagName, String sort) {
        String kw   = (keyword != null && !keyword.trim().isEmpty()) ? keyword.trim() : null;
        String auth = (author != null && !author.trim().isEmpty()) ? author.trim().toLowerCase() : null;
        String tag  = (tagName != null && !tagName.trim().isEmpty()) ? tagName.trim().toLowerCase() : null;

        Sort sorting = "asc".equals(sort)
                ? Sort.by("publishedAt").ascending()
                : Sort.by("publishedAt").descending();

        return repository.searchPosts(kw, auth, tag, sorting);
    }

    public List<String> getAllAuthors() {
        return repository.findDistinctAuthors();
    }
}

