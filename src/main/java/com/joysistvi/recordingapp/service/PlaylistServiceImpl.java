package com.joysistvi.recordingapp.service;

import com.joysistvi.recordingapp.model.Playlist;
import com.joysistvi.recordingapp.repository.PlaylistRepository;

import java.util.ArrayList;
import java.util.List;

public class PlaylistServiceImpl implements PlaylistService {
    private final PlaylistRepository playlistRepository;

    public PlaylistServiceImpl(PlaylistRepository playlistRepository) {
        this.playlistRepository = playlistRepository;
    }

    @Override
    public List<Playlist> getAllActivePlaylists() {
        return playlistRepository.findAllActive();
    }

    @Override
    public List<Playlist> getAllArchivedPlaylists() {
        return playlistRepository.findAllArchived();
    }

    @Override
    public Playlist findById(int id) {
        if (id <= 0) {
            return null;
        }
        return playlistRepository.findById(id);
    }

    @Override
    public boolean createPlaylist(String name, int userId) {
        if (!isValidName(name) || !isValidUserId(userId)) {
            return false;
        }
        return playlistRepository.save(new Playlist(name.trim(), userId));
    }

    @Override
    public boolean updatePlaylist(int id, String name, int userId) {
        if (id <= 0) {
            System.out.println("Validation Error: Playlist ID must be greater than 0.");
            return false;
        }
        if (!isValidName(name) || !isValidUserId(userId)) {
            return false;
        }
        return playlistRepository.update(new Playlist(id, name.trim(), userId, false));
    }

    @Override
    public boolean deletePlaylist(int id) {
        if (!isValidPlaylistId(id)) {
            return false;
        }
        return playlistRepository.deleteById(id);
    }

    @Override
    public boolean archivePlaylist(int id) {
        if (!isValidPlaylistId(id)) {
            return false;
        }
        return playlistRepository.archiveById(id);
    }

    @Override
    public boolean restorePlaylist(int id) {
        if (!isValidPlaylistId(id)) {
            return false;
        }
        return playlistRepository.restoreById(id);
    }

    @Override
    public List<Playlist> searchPlaylists(String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) {
            System.out.println("Validation Error: Search keyword cannot be blank.");
            return new ArrayList<>();
        }
        return playlistRepository.searchByName(keyword.trim());
    }

    private boolean isValidName(String name) {
        if (name == null || name.trim().isEmpty()) {
            System.out.println("Validation Error: Playlist name cannot be blank.");
            return false;
        }
        if (name.trim().length() > 100) {
            System.out.println("Validation Error: Playlist name cannot exceed 100 characters.");
            return false;
        }
        return true;
    }

    private boolean isValidUserId(int userId) {
        if (userId <= 0) {
            System.out.println("Validation Error: User ID must be greater than 0.");
            return false;
        }
        return true;
    }

    private boolean isValidPlaylistId(int id) {
        if (id <= 0) {
            System.out.println("Validation Error: Playlist ID must be greater than 0.");
            return false;
        }
        return true;
    }
}
