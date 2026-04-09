/**
Copyright (c) 2024 Sami Menik, PhD. All rights reserved.
*/
package uga.menik.csx370.controllers;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.ModelAndView;

import uga.menik.csx370.models.FollowableUser;
import uga.menik.csx370.services.PeopleService;
import uga.menik.csx370.services.UserService;

/**
 * Handles /people URL and its sub URL paths.
 * Connects the UI to the Database for user discovery and following.
 */
@Controller
@RequestMapping("/people")
public class PeopleController {

    private final PeopleService peopleService;
    private final UserService userService;

    // Hint from instructor: Added constructor with @Autowired for Dependency Injection
    @Autowired
    public PeopleController(PeopleService peopleService, UserService userService) {
        this.peopleService = peopleService;
        this.userService = userService;
    }

    /**
     * Serves the /people web page.
     * Requirement: List all users EXCEPT the logged-in user with their last post time.
     */
    @GetMapping
    public ModelAndView webpage(@RequestParam(name = "error", required = false) String error) {
        
        // Ensure user is logged in before viewing people
        if (!userService.isAuthenticated()) {
            return new ModelAndView("redirect:/login");
        }

        ModelAndView mv = new ModelAndView("people_page");

        // 1. Get the current logged-in user's ID
        String currentUserId = userService.getLoggedInUser().getUserId();

        // 2. FETCH ACTUAL DATA: Replace Utility sample data with database results
        // This fulfills the "No logged-in user" and "Last post time" requirements
        List<FollowableUser> followableUsers = peopleService.getFollowableUsers(currentUserId);
        mv.addObject("users", followableUsers);

        // Handle error messages if any
        mv.addObject("errorMessage", error);

        // Show "No Content" if database returns an empty list
        if (followableUsers.isEmpty()) {
            mv.addObject("isNoContent", true);
        }
        
        return mv;
    }

    /**
     * This function handles user follow and unfollow.
     * URL Example: http://localhost:8081/people/2/follow/true
     */
    @GetMapping("{userId}/follow/{isFollow}")
    public String followUnfollowUser(@PathVariable("userId") String targetUserId,
                                     @PathVariable("isFollow") Boolean isFollow) {
        
        String currentUserId = userService.getLoggedInUser().getUserId();
        boolean success;

        // Interaction with the database via PeopleService
        if (isFollow) {
            success = peopleService.followUser(currentUserId, targetUserId);
        } else {
            success = peopleService.unfollowUser(currentUserId, targetUserId);
        }

        if (success) {
            // Success: Refresh the people page to show updated button state
            return "redirect:/people";
        }

        // Failure: Redirect with an error message
        String message = URLEncoder.encode("Failed to update follow status. Please try again.",
                StandardCharsets.UTF_8);
        return "redirect:/people?error=" + message;
    }

}