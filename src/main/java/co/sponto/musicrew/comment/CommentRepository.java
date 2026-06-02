package co.sponto.musicrew.comment;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

public interface CommentRepository extends JpaRepository<Comment, Long> {

    List<Comment> findByListingIdOrderByCreatedAtAsc(Long listingId);

    @org.springframework.transaction.annotation.Transactional
    @org.springframework.data.jpa.repository.Modifying
    void deleteByListingId(Long listingId);

    long countByListingId(Long listingId);

}
