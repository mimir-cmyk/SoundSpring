package com.soundspring.soundspring.entity;

import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Entity //db entity
@Table(name = "albums") //which table it maps to
public class Album {

    @Id //primary key
    @GeneratedValue(strategy = GenerationType.IDENTITY) //generate id automatically(identity) when inserted
    private Long id;

    @Column(nullable = false, length = 200)
    private String title;

    @Column(nullable = false)
    private Integer releaseYear;

    private String coverImagePath;

    @ManyToOne(fetch = FetchType.LAZY)  //relationship w artist
    @JoinColumn(name = "artist_id", nullable = false) //fk
    private Artist artist;

    @ManyToMany
    @JoinTable(  //junction table
            name = "album_genres",
            joinColumns = @JoinColumn(name = "album_id"),
            inverseJoinColumns = @JoinColumn(name = "genre_id")
    )
    private Set<Genre> genres = new HashSet<>();

    @OneToMany(mappedBy = "album") //relationship with songs/ song entity field "album" defines the foreign key mapping
    private List<Song> songs = new ArrayList<>();

    @OneToMany(mappedBy = "album")
    private List<Review> reviews = new ArrayList<>();

    protected Album() {
    }

    public Album(String title, Integer releaseYear, Artist artist) {
        this.title = title;
        this.releaseYear = releaseYear;
        this.artist = artist;
    }

    public Long getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public Integer getReleaseYear() {
        return releaseYear;
    }

    public String getCoverImagePath() {
        return coverImagePath;
    }

    public Artist getArtist() {
        return artist;
    }

    public Set<Genre> getGenres() {
        return genres;
    }

    public List<Song> getSongs() {
        return songs;
    }

    public List<Review> getReviews() {
        return reviews;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public void setReleaseYear(Integer releaseYear) {
        this.releaseYear = releaseYear;
    }

    public void setCoverImagePath(String coverImagePath) {
        this.coverImagePath = coverImagePath;
    }

    public void setArtist(Artist artist) {
        this.artist = artist;
    }

    public void setGenres(Set<Genre> genres) {
        this.genres = genres;
    }
}
