/**
Copyright (c) 2024 Sami Menik, PhD. All rights reserved.

This is a project developed by Dr. Menik to give the students an opportunity to apply database concepts learned in the class in a real world project. Permission is granted to host a running version of this software and to use images or videos of this work solely for the purpose of demonstrating the work to potential employers. Any form of reproduction, distribution, or transmission of the software's source code, in part or whole, without the prior written consent of the copyright owner, is strictly prohibited.
*/
package uga.menik.csx370.controllers;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.sql.SQLException;
import java.util.List;
import uga.menik.csx370.utility.Utility;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.ModelAndView;

import uga.menik.csx370.models.Post;
import uga.menik.csx370.services.PostService;
import uga.menik.csx370.services.UserService;

/**
 * This controller handles the home page and some of it's sub URLs.
 */
@Controller
@RequestMapping
public class HomeController {

    private final PostService postService;
    private final UserService userService;

    @Autowired
    public HomeController(PostService postService, UserService userService) {
        this.postService = postService;
        this.userService = userService;
    }

    /**
     * This is the specific function that handles the root URL itself.
     */
    @GetMapping("/")
    public ModelAndView webpage(@RequestParam(name = "error", required = false) String error) {
        ModelAndView mv = new ModelAndView("home_page");

        if (!userService.isAuthenticated()) {
            return new ModelAndView("redirect:/login");
        }

        List<Post> posts;
        try {
            String loggedInUserId = userService.getLoggedInUser().getUserId();
            posts = postService.getHomeFeed(loggedInUserId);
        } catch (SQLException e) {
            e.printStackTrace();
            posts = Utility.createSamplePostsListWithoutComments();
            error = "Failed to load home posts. Please try again.";
        }

        mv.addObject("posts", posts);
        mv.addObject("trending", postService.getTrendingHashtags());
        mv.addObject("errorMessage", error);

        if (posts.isEmpty()) {
            mv.addObject("isNoContent", true);
        }

        return mv;
    }

    /**
     * This function handles the /createpost URL.
     */
    @PostMapping("/createpost")
    public String createPost(@RequestParam(name = "posttext") String postText) {
        System.out.println("User is creating post: " + postText);

        if (postText == null || postText.trim().isEmpty()) {
            String message = URLEncoder.encode("Post cannot be empty.", StandardCharsets.UTF_8);
            return "redirect:/?error=" + message;
        }

        String loggedInUserId = userService.getLoggedInUser().getUserId();
        try {
            boolean success = postService.createPost(loggedInUserId, postText);
            if (success) {
                return "redirect:/";
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        String message = URLEncoder.encode("Failed to create the post. Please try again.",
                StandardCharsets.UTF_8);
        return "redirect:/?error=" + message;
    }

}