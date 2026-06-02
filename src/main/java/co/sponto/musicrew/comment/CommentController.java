package co.sponto.musicrew.comment;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import co.sponto.musicrew.user.User;
import co.sponto.musicrew.user.UserService;

@Controller
public class CommentController {

    private final CommentService commentService;
    private final UserService userService;

    public CommentController(CommentService commentService, UserService userService) {
        this.commentService = commentService;
        this.userService = userService;
    }

    @PostMapping("/listings/{listingId}/comments")
    public String createComment(@PathVariable Long listingId,
            @RequestParam String body,
            @AuthenticationPrincipal UserDetails principal,
            RedirectAttributes redirect) {
        User me = userService.getByEmail(principal.getUsername());

        try {
            commentService.create(me, listingId, body);
        } catch (IllegalArgumentException e) {
            redirect.addFlashAttribute("error", "Comment failed to write");
        }

        return "redirect:/listings/" + listingId;
    }

    @PostMapping("/listings/{commentId}/delete")
    public String deleteComment(@PathVariable Long commentId,
            @RequestParam Long listingId,
            @AuthenticationPrincipal UserDetails principal,
            RedirectAttributes redirect) {
        User me = userService.getByEmail(principal.getUsername());

        try {
            commentService.delete(me, commentId);
        } catch (SecurityException e) {
            redirect.addFlashAttribute("error", "You can't delete this comment.");
        } catch (IllegalArgumentException e) {
            redirect.addFlashAttribute("error", e.getMessage());
        }

        return "redirect:/listings/" + listingId;
    }

}
