package com.soundspring.soundspring.entity;

import com.soundspring.soundspring.exception.BusinessException;
import org.springframework.http.HttpStatus;
import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "bookings")
public class Booking {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Integer quantity;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal totalPrice;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private BookingStatus status = BookingStatus.RESERVED;

    @Column(nullable = false)
    private LocalDateTime bookedAt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "concert_id", nullable = false)
    private Concert concert;

    protected Booking() {
    }

    public Booking(Integer quantity, User user, Concert concert) {
        if (quantity == null || quantity <= 0) {
            throw new BusinessException(HttpStatus.BAD_REQUEST, "booking.quantity");
        }

        this.quantity = quantity;
        this.user = user;
        this.concert = concert;
        this.totalPrice = concert.getTicketPrice().multiply(BigDecimal.valueOf(quantity));
        this.status = BookingStatus.RESERVED;
    }

    @PrePersist //before saving to db
    protected void onCreate() {
        bookedAt = LocalDateTime.now();
    }

    public void cancel() {
        if (status == BookingStatus.CANCELLED) {
            throw new BusinessException(HttpStatus.CONFLICT, "booking.cancelled");
        }

        status = BookingStatus.CANCELLED;
    }

    public Long getId() {
        return id;
    }

    public Integer getQuantity() {
        return quantity;
    }

    public BigDecimal getTotalPrice() {
        return totalPrice;
    }

    public BookingStatus getStatus() {
        return status;
    }

    public LocalDateTime getBookedAt() {
        return bookedAt;
    }

    public User getUser() {
        return user;
    }

    public Concert getConcert() {
        return concert;
    }
}
