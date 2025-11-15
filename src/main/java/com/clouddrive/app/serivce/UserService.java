package com.clouddrive.app.serivce;



import com.clouddrive.app.model.User;
import com.clouddrive.app.repository.UserRepository;
import org.hibernate.boot.model.process.internal.UserTypeResolution;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Optional;

@Service
public class UserService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    public void registerUser(User user){
        System.out.println("user is : "+user.toString());
        if(userRepository.existsByUserName(user.getUserName())){
            System.out.println("user already exists error");
            throw new RuntimeException("Username is already in use");
        }
        if(userRepository.existsByEmail(user.getEmail())){
            System.out.println("email already exists error");
            throw new RuntimeException("Email is already in use");
        }
        try{

            User registerUser = new User();
            registerUser.setUserName(user.getUserName());
            registerUser.setEmail(user.getEmail());
            registerUser.setPassword(passwordEncoder.encode(user.getPassword()));
            registerUser.setCreatedAt(LocalDateTime.now());
            System.out.println("register user : "+registerUser.toString());
            userRepository.save(registerUser);

        }catch(Exception e){
            System.out.println("exception user : "+e.getMessage());
            throw new RuntimeException("Error in registering user"+e.getMessage());

        }


    }

    public User findUserByUserName(String userName){
        Optional<User> user = userRepository.findByUserName(userName);
        if(user.isPresent()){
            return user.get();
        }
        else{
            throw new RuntimeException("user not found.");
        }

    }


    public String getCurrentUserName(){
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        System.out.println("Current user : "+authentication);
        if(authentication != null && authentication.isAuthenticated()){
            Object principal = authentication.getPrincipal();
            if(principal instanceof org.springframework.security.core.userdetails.User){
                return ((org.springframework.security.core.userdetails.User) principal).getUsername();
            }else{
                return null;
            }
        }else{
            System.out.println("Current user : null"+authentication);
            throw new RuntimeException("User is not authenticated");
        }
    }

    public Long getCurrentUserId(){
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if(authentication != null && authentication.isAuthenticated()){
            Object principal = authentication.getPrincipal();
            if(principal instanceof User){
                return ((User)principal).getId();
            }
            else{
                return null;
            }
        }else{
            throw new RuntimeException("User is not authenticated");
        }

    }

}
