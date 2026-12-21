package com.soundspring.soundspring.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "concerts")
public class Concert {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 200)
    private String title;

    @Column(nullable = false, length = 150)
    private String venue;

    @Column(nullable = false, length = 100)
    private String city;

    @Column(nullable = false)
    private LocalDateTime concertDate;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal ticketPrice;

    @Column(nullable = false)
    private Integer totalCapacity;

    @Column(nullable = false)
    private Integer availableTickets;

    private String posterImagePath;

    @Version
    private Long version;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "artist_id", nullable = false)
    private Artist artist;

    @OneToMany(mappedBy = "concert")
    private List<Booking> bookings = new ArrayList<>();

    protected Concert() {
    }

    public Concert(String title, String venue, String city,
                   LocalDateTime concertDate, BigDecimal ticketPrice,
                   Integer totalCapacity, Artist artist) {
        this.title = title;
        this.venue = venue;
        this.city = city;
        this.concertDate = concertDate;
        this.ticketPrice = ticketPrice;
        this.totalCapacity = totalCapacity;
        this.availableTickets = totalCapacity;
        this.artist = artist;
    }

    public Long getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getVenue() {
        return venue;
    }

    public String getCity() {
        return city;
    }

    public LocalDateTime getConcertDate() {
        return concertDate;
    }

    public BigDecimal getTicketPrice() {
        return ticketPrice;
    }

    public Integer getTotalCapacity() {
        return totalCapacity;
    }

    public Integer getAvailableTickets() {
        return availableTickets;
    }

    public String getPosterImagePath() {
        return posterImagePath;
    }

    public Long getVersion() {
        return version;
    }

    public Artist getArtist() {
        return artist;
    }

    public List<Booking> getBookings() {
        return bookings;
    }

    public void setPosterImagePath(String posterImagePath) {
        this.posterImagePath = posterImagePath;
    }
    public void updateDetails(String title, String venue, String city,
                              LocalDateTime concertDate, BigDecimal ticketPrice,
                              Integer totalCapacity, Artist artist) {

        int booked = this.totalCapacity - this.availableTickets;

        if (totalCapacity < booked) {
            throw new IllegalStateException(
                    "Capacity cannot be lower than the " + booked
                            + " tickets already booked");
        }

        this.title = title;
        this.venue = venue;
        this.city = city;
        this.concertDate = concertDate;
        this.ticketPrice = ticketPrice;
        this.totalCapacity = totalCapacity;
        this.availableTickets = totalCapacity - booked;
        this.artist = artist;
    }

    public void reserveTickets(int quantity) {
        if (quantity <= 0 || quantity > availableTickets) {
            throw new IllegalArgumentException("Invalid ticket quantity or insufficient availability");
        }
        availableTickets -= quantity;
    }

    public void releaseTickets(int quantity) {
        if (quantity <= 0 ||
                availableTickets + quantity > totalCapacity) {
            throw new IllegalArgumentException(
                    "Invalid number of tickets to release"
            );
        }
        availableTickets += quantity;
    }
}
