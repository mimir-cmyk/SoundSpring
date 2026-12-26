package com.soundspring.soundspring.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import com.soundspring.soundspring.entity.*;
import com.soundspring.soundspring.repository.*;
import com.soundspring.soundspring.service.SampleDataService;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Configuration
public class DataInitializer {
    private static final Logger log = LoggerFactory.getLogger(DataInitializer.class);

    @Bean
    CommandLineRunner initializeData(
            ArtistRepository artistRepository,
            GenreRepository genreRepository,
            SongRepository songRepository,
            ConcertRepository concertRepository,
            SampleDataService sampleDataService) {

        return args -> {


            // 1. ARTISTS
            Artist radiohead = getOrCreateArtist(
                    artistRepository,
                    "Radiohead",
                    "English alternative rock band.",
                    "United Kingdom");

            Artist arcticMonkeys = getOrCreateArtist(
                    artistRepository,
                    "Arctic Monkeys",
                    "English indie rock band.",
                    "United Kingdom");

            Artist tserili = getOrCreateArtist(
                    artistRepository,
                    "Tserili",
                    "Georgian alternative rock and post-punk band.",
                    "Georgia");

            // 2. GENRES
            Genre alternative = getOrCreateGenre(
                    genreRepository, "Alternative Rock");

            Genre indie = getOrCreateGenre(
                    genreRepository, "Indie Rock");

            Genre postPunk = getOrCreateGenre(
                    genreRepository, "Post Punk");

            // 3. ALBUMS
            Album okComputer = sampleDataService.getOrCreateAlbum(
                    "OK Computer", 1997, radiohead, alternative);

            Album inRainbows = sampleDataService.getOrCreateAlbum(
                    "In Rainbows", 2007, radiohead, alternative);

            Album am = sampleDataService.getOrCreateAlbum(
                    "AM", 2013, arcticMonkeys, indie, alternative);

            Album skhivi = sampleDataService.getOrCreateAlbum(
                    "Skhivi", 2005, tserili, postPunk, alternative);



            // 4. SONGS
            addSong(songRepository, "Airbag", 284, 1, okComputer);
            addSong(songRepository, "Paranoid Android", 383, 2, okComputer);
            addSong(songRepository, "No Surprises", 229, 10, okComputer);

            addSong(songRepository, "15 Step", 237, 1, inRainbows);
            addSong(songRepository, "Nude", 255, 3, inRainbows);

            addSong(songRepository, "Do I Wanna Know?", 272, 1, am);
            addSong(songRepository, "R U Mine?", 201, 2, am);
            addSong(songRepository, "Arabella", 207, 4, am);

            addSong(songRepository, "Shishveli kheebi", 360, 1, skhivi);
            addSong(songRepository, "Aravin ar chans", 288, 3, skhivi);
            addSong(songRepository, "Dzma", 270, 7, skhivi);

            // 5. CONCERTS
            addConcert(
                    concertRepository,
                    "Radiohead Live",
                    "Royal Arena",
                    "London",
                    LocalDateTime.now().plusMonths(2),
                    "75.00",
                    500,
                    radiohead);

            addConcert(
                    concertRepository,
                    "Arctic Monkeys Live",
                    "Music Hall",
                    "Manchester",
                    LocalDateTime.now().plusMonths(3),
                    "60.00",
                    400,
                    arcticMonkeys);

            addConcert(
                    concertRepository,
                    "Tserili live",
                    "Rero Music Hall",
                    "Kutaisi",
                    LocalDateTime.now().plusMonths(5),
                    "67.00",
                    300,
                    tserili);

            addConcert(
                    concertRepository,
                    "Radiohead Acoustic Night",
                    "Concert Hall",
                    "Berlin",
                    LocalDateTime.now().plusMonths(5),
                    "55.00",
                    250,
                    radiohead);

            log.info(
                    "SoundSpring sample data checked successfully!");
        };
    }

    // Find artist or create a new one
    private Artist getOrCreateArtist(
            ArtistRepository repository,
            String name,
            String biography,
            String country) {

        return repository.findByNameIgnoreCase(name)
                .orElseGet(() -> repository.save(
                        new Artist(name, biography, country)));
    }

    // Find genre or create a new one
    private Genre getOrCreateGenre(
            GenreRepository repository,
            String name) {

        return repository.findByNameIgnoreCase(name)
                .orElseGet(() -> repository.save(
                        new Genre(name)));
    }

    // Insert songs only when their track number does not exist
    private void addSong(
            SongRepository repository,
            String title,
            int duration,
            int track,
            Album album) {

        boolean exists = repository
                .findByAlbumIdOrderByTrackNumberAsc(album.getId())
                .stream()
                .anyMatch(song ->
                        song.getTrackNumber().equals(track));

        if (!exists) {
            repository.save(
                    new Song(title, duration, track, album));
        }
    }

    private void addConcert(
            ConcertRepository repository,
            String title,
            String venue,
            String city,
            LocalDateTime date,
            String price,
            int capacity,
            Artist artist) {

        boolean exists = repository.findAll().stream()
                .anyMatch(concert ->
                        concert.getTitle().equalsIgnoreCase(title)
                                && concert.getArtist().getId()
                                .equals(artist.getId()));

        if (!exists) {
            repository.save(
                    new Concert(
                            title,
                            venue,
                            city,
                            date,
                            new BigDecimal(price),
                            capacity,
                            artist));
        }
    }

    // 6. MAINTENANCE ACCOUNT
    @Bean
    CommandLineRunner initializeMaintainer(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder,
            @Value("${soundspring.maintainer.password:}")
            String maintainerPassword) {

        return args -> {

            if (userRepository.existsByUsername("maintainer")) {
                return;
            }

            if (maintainerPassword.isBlank()) {
                log.info(
                        "Maintainer account not created: password not configured.");
                return;
            }

            User maintainer = new User(
                    "maintainer",
                    "maintainer@soundspring.local",
                    passwordEncoder.encode(maintainerPassword));

            maintainer.setRole(Role.MAINTAINER);

            userRepository.save(maintainer);

            log.info("Maintainer account created.");
        };
    }
}
