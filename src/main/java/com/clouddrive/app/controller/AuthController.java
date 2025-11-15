package com.clouddrive.app.controller;

import com.clouddrive.app.model.User;
import com.clouddrive.app.serivce.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;

@Controller
public class AuthController {

    @Autowired
    private UserService userService;


    @GetMapping("/auth/login")
    public String login(){
        return "login";
    }

    @GetMapping("/auth/register")
    public String register(){
        return "register";
    }



    @PostMapping("/auth/register")
    public String register(Model model, @ModelAttribute("user") User user){

        try{
            userService.registerUser(user);
            model.addAttribute("successMessage", "User has been registered successfully");
            System.out.println("user model is : "+user.toString());
            return "register-successful";
        }catch(RuntimeException e){
            System.out.println("error is : "+e.getMessage());
            model.addAttribute("errorMessage", e.getMessage());
            return "register";
        }

    }

    @GetMapping("/")
    public String index(){
        return "redirect:/auth/login";
    }

    @GetMapping("/auth/logout")
    public String logout(){
        SecurityContext context = SecurityContextHolder.getContext();
        context.setAuthentication(null);
        return "redirect:/auth/login";
    }

}
