package com.soundspring.soundspring.entity;

import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "artists")
public class Artist {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 150)
    private String name;

    @Column(length = 2000)
    private String biography;

    @Column(length = 100)
    private String country;

    @OneToMany(mappedBy = "artist")
    private List<Album> albums = new ArrayList<>();

    @OneToMany(mappedBy = "artist")
    private List<Concert> concerts = new ArrayList<>();

    protected Artist() {
    }

    public Artist(String name, String biography, String country) {
        this.name = name;
        this.biography = biography;
        this.country = country;
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getBiography() {
        return biography;
    }

    public String getCountry() {
        return country;
    }

    public List<Album> getAlbums() {
        return albums;
    }

    public List<Concert> getConcerts() {
        return concerts;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setBiography(String biography) {
        this.biography = biography;
    }

    public void setCountry(String country) {
        this.country = country;
    }


}
