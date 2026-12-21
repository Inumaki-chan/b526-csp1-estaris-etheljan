package com.joysistvi.recordingapp.cliview;

import com.joysistvi.recordingapp.model.Playlist;
import com.joysistvi.recordingapp.service.PlaylistService;

import java.util.List;
import java.util.Scanner;

public class PlaylistView {
    private final PlaylistService playlistService;
    private final Scanner scanner;

    public PlaylistView(PlaylistService playlistService, Scanner scanner) {
        this.playlistService = playlistService;
        this.scanner = scanner;
    }

    public void handleMenu() {
        while (true) {
            System.out.println("\n=== PLAYLIST MANAGEMENT ===");
            System.out.println("1. View Active Playlists");
            System.out.println("2. Create Playlist");
            System.out.println("3. Update Playlist");
            System.out.println("4. Search Playlists");
            System.out.println("5. Archive Playlist");
            System.out.println("6. Restore Playlist");
            System.out.println("7. Permanently Delete Playlist");
            System.out.println("0. Back");

            int choice = promptForInt("Choose an option: ");
            switch (choice) {
                case 1 -> {
                    displayPlaylists("----- Active Playlists -----", playlistService.getAllActivePlaylists());
                    pressEnterToContinue();
                }
                case 2 -> {
                    promptCreatePlaylist();
                    pressEnterToContinue();
                }
                case 3 -> {
                    promptUpdatePlaylist();
                    pressEnterToContinue();
                }
                case 4 -> {
                    promptSearchPlaylists();
                    pressEnterToContinue();
                }
                case 5 -> {
                    promptArchivePlaylist();
                    pressEnterToContinue();
                }
                case 6 -> {
                    if (promptRestorePlaylist()) {
                        pressEnterToContinue();
                    }
                }
                case 7 -> {
                    promptDeletePlaylist();
                    pressEnterToContinue();
                }
                case 0 -> {
                    return;
                }
                default -> {
                    System.out.println("Invalid option. Please try again.");
                    pressEnterToContinue();
                }
            }
        }
    }

    private void promptCreatePlaylist() {
        System.out.println("\n=== CREATE PLAYLIST ===");
        System.out.print("Enter playlist name: ");
        String name = scanner.nextLine();
        int userId = promptForInt("Enter owner user ID: ");

        if (playlistService.createPlaylist(name, userId)) {
            System.out.println("Playlist created successfully.");
        } else {
            System.out.println("Failed to create playlist.");
        }
    }

    private void promptUpdatePlaylist() {
        System.out.println("\n=== UPDATE PLAYLIST ===");
        displayPlaylists("----- Active Playlists -----", playlistService.getAllActivePlaylists());
        int id = promptForInt("Enter playlist ID to update: ");
        Playlist playlist = playlistService.findById(id);

        if (playlist == null) {
            System.out.println("Active playlist with ID " + id + " not found.");
            return;
        }

        String name = promptOptionalString("Playlist Name", playlist.getName());
        int userId = promptOptionalInt("Owner User ID", playlist.getUserId());
        if (playlistService.updatePlaylist(id, name, userId)) {
            System.out.println("Playlist updated successfully.");
        } else {
            System.out.println("Playlist update failed.");
        }
    }

    private void promptSearchPlaylists() {
        System.out.println("\n=== SEARCH PLAYLISTS ===");
        System.out.print("Enter playlist name keyword: ");
        String keyword = scanner.nextLine();
        displayPlaylists("----- Search Results -----", playlistService.searchPlaylists(keyword));
    }

    private void promptArchivePlaylist() {
        System.out.println("\n=== ARCHIVE PLAYLIST ===");
        displayPlaylists("----- Active Playlists -----", playlistService.getAllActivePlaylists());
        int id = promptForInt("Enter playlist ID to archive: ");
        if (playlistService.archivePlaylist(id)) {
            System.out.println("Playlist archived successfully.");
        } else {
            System.out.println("Playlist was not archived; check the ID.");
        }
    }

    private boolean promptRestorePlaylist() {
        System.out.println("\n=== RESTORE PLAYLIST ===");
        List<Playlist> archivedPlaylists = playlistService.getAllArchivedPlaylists();
        displayPlaylists("----- Archived Playlists -----", archivedPlaylists);
        if (archivedPlaylists.isEmpty()) {
            System.out.println("There are no archived playlists to restore.");
            return false;
        }

        int id = promptForInt("Enter playlist ID to restore: ");
        if (playlistService.restorePlaylist(id)) {
            System.out.println("Playlist restored successfully.");
        } else {
            System.out.println("Playlist was not restored; check the ID.");
        }
        return true;
    }

    private void promptDeletePlaylist() {
        System.out.println("\n=== DELETE PLAYLIST ===");
        displayPlaylists("----- Active Playlists -----", playlistService.getAllActivePlaylists());
        int id = promptForInt("Enter playlist ID to permanently delete: ");
        if (playlistService.deletePlaylist(id)) {
            System.out.println("Playlist permanently deleted.");
        } else {
            System.out.println("Playlist was not deleted; check the ID.");
        }
    }

    private void displayPlaylists(String header, List<Playlist> playlists) {
        String border = "+------+--------------------------------+---------+";
        System.out.println("\n" + header);
        System.out.println(border);
        System.out.printf("| %-4s | %-30s | %-7s |%n", "ID", "Playlist Name", "User ID");
        System.out.println(border);

        if (playlists == null || playlists.isEmpty()) {
            System.out.printf("| %-47s |%n", "No playlists found.");
        } else {
            for (Playlist playlist : playlists) {
                System.out.printf("| %-4d | %-30s | %-7d |%n",
                        playlist.getId(), truncate(playlist.getName(), 30), playlist.getUserId());
            }
        }
        System.out.println(border);
    }

    private String promptOptionalString(String label, String currentValue) {
        System.out.print(label + " [" + currentValue + "] (Enter to keep): ");
        String input = scanner.nextLine().trim();
        return input.isEmpty() ? currentValue : input;
    }

    private int promptOptionalInt(String label, int currentValue) {
        while (true) {
            System.out.print(label + " [" + currentValue + "] (Enter to keep): ");
            String input = scanner.nextLine().trim();
            if (input.isEmpty()) {
                return currentValue;
            }
            try {
                return Integer.parseInt(input);
            } catch (NumberFormatException e) {
                System.out.println("Invalid input. Enter a valid number or press Enter to keep [" + currentValue + "].");
            }
        }
    }

    private int promptForInt(String promptMessage) {
        while (true) {
            System.out.print(promptMessage);
            String input = scanner.nextLine().trim();
            try {
                return Integer.parseInt(input);
            } catch (NumberFormatException e) {
                System.out.println("Invalid input. Please enter a valid number.");
            }
        }
    }

    private String truncate(String text, int maxLength) {
        if (text == null) {
            return "";
        }
        if (text.length() <= maxLength) {
            return text;
        }
        if (maxLength <= 3) {
            return text.substring(0, maxLength);
        }
        return text.substring(0, maxLength - 3) + "...";
    }

    private void pressEnterToContinue() {
        System.out.print("\nPress Enter to continue...");
        scanner.nextLine();
    }
}
