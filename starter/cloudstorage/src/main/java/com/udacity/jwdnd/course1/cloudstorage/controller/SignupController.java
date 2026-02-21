package com.udacity.jwdnd.course1.cloudstorage.controller;

import com.udacity.jwdnd.course1.cloudstorage.model.User;
import com.udacity.jwdnd.course1.cloudstorage.services.UserService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/signup")
public class SignupController {

    private final UserService userService;

    SignupController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping
    public String getSignUpPage() {
        return "signup";
    }

    @PostMapping
    public String signUp(@ModelAttribute User user, Model model, RedirectAttributes redirectAttributes) {
        String signUpError = null;

        if(userService.isUserNameAvailable(user.getUserName())){
            int rowsAdded= userService.createUser(user);
            if(rowsAdded<0){
                signUpError = "There was a problem signing you up. Pleas try again.";
            }
        }else{
            signUpError = "Username is already in use.";
        }

        if(signUpError == null){
            redirectAttributes.addFlashAttribute("signUpSuccess", true);
            return "redirect:/login";
        }else{

            model.addAttribute("signUpError", signUpError);
            return "signup";
        }
    }
}
