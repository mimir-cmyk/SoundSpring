package com.soundspring.soundspring.repository;

import com.soundspring.soundspring.entity.Song;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SongRepository extends JpaRepository<Song, Long> {

    List<Song> findByAlbumIdOrderByTrackNumberAsc(Long albumId);
}
