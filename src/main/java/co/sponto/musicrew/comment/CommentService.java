package co.sponto.musicrew.comment;

import java.util.List;

import org.springframework.stereotype.Service;

import co.sponto.musicrew.block.BlockService;
import co.sponto.musicrew.listing.Listing;
import co.sponto.musicrew.listing.ListingRepository;
import co.sponto.musicrew.user.User;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CommentService {

    private final CommentRepository commentRepository;
    private final ListingRepository listingRepository;
    private final BlockService blockService;

    public CommentService(CommentRepository commentRepository, ListingRepository listingRepository,
            BlockService blockService) {
        this.commentRepository = commentRepository;
        this.listingRepository = listingRepository;
        this.blockService = blockService;
    }

    @Transactional
    public Comment create(User author, Long listingId, String body) {
        if (body == null || body.trim().isEmpty()) {
            throw new IllegalArgumentException("Comment cannot be empty");
        }

        Listing listing = listingRepository.findById(listingId)
                .orElseThrow(() -> new IllegalArgumentException("Listing not found: " + listingId));

        return commentRepository.save(new Comment(listing, author, body.trim()));
    }

    @Transactional
    public void delete(User caller, Long commentId) {
        Comment comment = commentRepository.findById(commentId)
                .orElseThrow(() -> new IllegalArgumentException("Comment not found: " + commentId));

        if (!caller.getId().equals(comment.getAuthor().getId())
                && !caller.getId().equals(comment.getListing().getUser().getId())) {
            throw new SecurityException("Not allowed to delete this comment");
        }
        commentRepository.delete(comment);
    }

    public List<Comment> listForListing(Long listingId, User viewer) {
        List<Comment> lists = commentRepository.findByListingIdOrderByCreatedAtAsc(listingId);
        if (viewer == null || viewer.getId() == null) {
            return lists;
        }

        return lists.stream()
                .filter(c -> !blockService.isBlockedBetween(viewer.getId(), c.getAuthor().getId()))
                .toList();
    }

}
