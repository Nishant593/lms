package org.lms.consumer;

import lombok.RequiredArgsConstructor;
import org.lms.model.Book;
import org.lms.model.Member;
import org.lms.model.Wishlist;
import org.lms.service.BookService;
import org.lms.service.MemberService;
import org.lms.service.WishlistService;
import org.lms.service.queue.RabbitMQConfig;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.transaction.annotation.Transactional;

@Component
@RequiredArgsConstructor
public class LmsNotifier {

    private final BookService bookService;
    private final WishlistService wishlistService;
    private final MemberService memberService;

    @RabbitListener(queues = RabbitMQConfig.QUEUE_NAME)
    @Transactional(readOnly = true)
    public void handleReturnNotification(Map<String, Object> message) {
        try {
            Integer bookId = (Integer) message.get("bookId");
            Book book = bookService.getBookById(bookId);
            List<Wishlist> wishlists = wishlistService.getActiveWishlistByBookId(bookId);

            List<Member> members = wishlists.stream()
                    .map(Wishlist::getMember)
                    .collect(Collectors.toList());
            for (Member member : members) {
                if (member.getIsDeleted()) {
                    continue;
                }
                System.out.println("-------------------------------------------------------");
                System.out.println("LMS NOTIFICATION SYSTEM");
                System.out.println("Processing notification for: " + member.getFirstName() + " " + member.getLastName());
                System.out.println("Processing notification for: " + member.getEmail());
                System.out.println("Book: " + book.getTitle());
                System.out.println("Action: Sending email to let you know that the book is available.");
                System.out.println("-------------------------------------------------------");
            }
            // In a real app, we can use send grid and email template to send bulk email.
        } catch (Exception e) {
            System.err.println("Error processing RabbitMQ message: " + e.getMessage());
        }
    }
}