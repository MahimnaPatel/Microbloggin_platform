package uga.menik.csx370.controllers;

import java.sql.SQLException;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.ModelAndView;

import uga.menik.csx370.models.Post;
import uga.menik.csx370.services.PostService;
import uga.menik.csx370.services.UserService;

@Controller
@RequestMapping("/hashtagsearch")
public class HashtagSearchController {

    private final PostService postService;
    private final UserService userService;

    @Autowired
    public HashtagSearchController(PostService postService, UserService userService) {
        this.postService = postService;
        this.userService = userService;
    }

    /**
     * This function handles the /hashtagsearch URL itself.
     * This URL can process a request parameter with name hashtags.
     * In the browser the URL will look something like below:
     * http://localhost:8081/hashtagsearch?hashtags=%23amazing+%23fireworks
     * Note: the value of the hashtags is URL encoded.
     */
    @GetMapping
    public ModelAndView webpage(@RequestParam(name = "hashtags") String hashtags) {
        if (!userService.isAuthenticated()) {
            return new ModelAndView("redirect:/login");
        }

        System.out.println("User is searching: " + hashtags);
        ModelAndView mv = new ModelAndView("posts_page");

        try {
            String loggedInUserId = userService.getLoggedInUser().getUserId();
            List<Post> posts = postService.getPostsByHashtags(hashtags, loggedInUserId);
            mv.addObject("posts", posts);

            if (posts.isEmpty()) {
                mv.addObject("isNoContent", true);
            }
        } catch (SQLException e) {
            e.printStackTrace();
            mv.addObject("errorMessage", "Failed to search posts. Please try again.");
        }

        return mv;
    }
}