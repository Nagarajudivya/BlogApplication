package com.BlogPostApplication.BlogApplication.Service;

import com.BlogPostApplication.BlogApplication.Repository.UserRepository;
import com.BlogPostApplication.BlogApplication.Entities.User;
import org.springframework.stereotype.Service;

@Service
public class UserService {
    private final UserRepository repository;

    public UserService(UserRepository repository){
        this.repository = repository;
    }

//    public boolean validateUser(String email, String password){
//        User user = UserRepository.findByEmailAndPassword(email, password);
//        if(user != null){
//            return true;
//        }
//        return false;
//    }
}
