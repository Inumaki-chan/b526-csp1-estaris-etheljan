
package com.joysistvi.recordingapp.cliview;

import com.joysistvi.recordingapp.model.Album;
import com.joysistvi.recordingapp.service.AlbumService;

import java.util.List;
import java.util.Scanner;

public class AlbumView {

    private final AlbumService albumService;
    private final Scanner scanner;

    public AlbumView(AlbumService albumService, Scanner scanner) {
        this.albumService = albumService;
        this.scanner = scanner;
    }

    public void handleMenu() {
        while (true) {
            System.out.println("\n=== MANAGE ALBUMS ===");
            System.out.println("1. View All Albums");
            System.out.println("2. Create Album");
            System.out.println("3. Update Album");
            System.out.println("4. Search Album");
            System.out.println("5. Archive Album");
            System.out.println("6. Restore Album");
            System.out.println("7. Delete Album");
            System.out.println("8. View Archived Albums");
            System.out.println("0. Back");

            int choice = promptForInt("Choose an option: ");

            switch (choice) {
                case 1 -> {
                    displayAllAlbums();
                    pressEnterToContinue();
                }
                case 2 -> {
                    promptCreateAlbum();
                    pressEnterToContinue();
                }
                case 3 -> {
                    promptUpdateAlbum();
                    pressEnterToContinue();
                }
                case 4 -> {
                    promptSearchAlbums();
                    pressEnterToContinue();
                }
                case 5 -> {
                    promptArchiveAlbum();
                    pressEnterToContinue();
                }
                case 6 -> {
                    promptRestoreAlbum();
                    pressEnterToContinue();
                }
                case 7 -> {
                    promptDeleteAlbum();
                    pressEnterToContinue();
                }
                case 8 -> {
                    displayArchivedAlbums();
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

    // Display all active albums
    public void displayAllAlbums() {
        printAlbumTable(
                "\n----- Active Albums -----",
                albumService.getAllActiveAlbums(),
                "No active albums found."
        );
    }

    // Display all archived albums
    public void displayArchivedAlbums() {
        List<Album> archivedAlbums = albumService.getAllArchivedAlbums();

        printAlbumTable(
                "\n----- Archived Albums -----",
                archivedAlbums,
                "No archived albums found."
        );
    }

    // Create album
    public void promptCreateAlbum() {
        System.out.println("\n=== CREATE ALBUM ===");

        System.out.print("Enter album name: ");
        String name = scanner.nextLine();

        int year = promptForInt("Enter release year (e.g. 2024): ");
        int artistId = promptForInt("Enter artist ID: ");

        boolean created = albumService.createAlbum(name, year, artistId);

        if (created) {
            System.out.println("Album '" + name.trim() + "' created successfully!");
        } else {
            System.out.println("Failed to create album.");
        }
    }

    // Update album
    public void promptUpdateAlbum() {
        System.out.println("\n=== UPDATE ALBUM ===");

        displayAllAlbums();

        int id = promptForInt("Enter Album ID to update: ");

        Album existingAlbum = albumService.getAlbumById(id);

        if (existingAlbum == null) {
            System.out.println("Album with ID " + id + " not found.");
            return;
        }

        String name = promptOptionalString(
                "Album Name",
                existingAlbum.getName()
        );

        int year = promptOptionalInt(
                "Release Year",
                existingAlbum.getYear()
        );

        int artistId = promptOptionalInt(
                "Artist ID",
                existingAlbum.getArtistId()
        );

        boolean updated = albumService.updateAlbum(
                id, name, year, artistId
        );

        if (updated) {
            System.out.println("Album updated successfully.");
        } else {
            System.out.println("Album update failed.");
        }
    }

    // Delete album
    public void promptDeleteAlbum() {
        System.out.println("\n=== DELETE ALBUM ===");

        displayAllAlbums();

        int id = promptForInt("Enter album ID to delete: ");

        boolean deleted = albumService.deleteAlbum(id);

        if (deleted) {
            System.out.println("Album ID " + id + " deleted successfully!");
        } else {
            System.out.println("No album deleted (check ID or linked songs).");
        }
    }

    // Archive album
    public void promptArchiveAlbum() {
        System.out.println("\n=== ARCHIVE ALBUM ===");

        displayAllAlbums();

        int id = promptForInt("Enter album ID to archive: ");

        boolean archived = albumService.archiveAlbum(id);

        if (archived) {
            System.out.println("Album ID " + id + " archived successfully!");
        } else {
            System.out.println("No album archived (check ID or input).");
        }
    }

    // Restore album
    public void promptRestoreAlbum() {
        System.out.println("\n=== RESTORE ALBUM ===");

        List<Album> archivedAlbums = albumService.getAllArchivedAlbums();

        printAlbumTable(
                "\n----- Archived Albums -----",
                archivedAlbums,
                "No archived albums found."
        );

        if (archivedAlbums == null || archivedAlbums.isEmpty()) {
            return;
        }

        int id = promptForInt("Enter album ID to restore: ");

        boolean restored = albumService.restoreAlbum(id);

        if (restored) {
            System.out.println("Album ID " + id + " restored successfully!");
        } else {
            System.out.println("No archived album restored (check ID or input).");
        }
    }

    // Search albums
    public void promptSearchAlbums() {
        System.out.println("\n=== SEARCH ALBUMS ===");

        System.out.print("Enter search keyword: ");
        String keyword = scanner.nextLine();

        List<Album> matches = albumService.searchAlbums(keyword);

        printAlbumTable(
                "\n----- Search Albums (Keyword: '" + keyword.trim() + "') -----",
                matches,
                "No matching active albums found."
        );
    }

    // Display album table
    private void printAlbumTable(
            String header,
            List<Album> albums,
            String emptyMessage) {

        String border = "+------+---------------------------+";

        System.out.println("\n" + header);
        System.out.println(border);
        System.out.printf("| %-4s | %-25s |%n", "ID", "Album Name");
        System.out.println(border);

        if (albums == null || albums.isEmpty()) {
            String message = (emptyMessage != null && !emptyMessage.isEmpty())
                    ? emptyMessage
                    : "No albums found.";

            System.out.printf("| %-32s |%n", truncate(message, 32));
            System.out.println(border);
            return;
        }

        for (Album album : albums) {
            String name = album.getName() != null
                    ? album.getName()
                    : "";

            System.out.printf(
                    "| %-4d | %-25s |%n",
                    album.getId(),
                    truncate(name, 25)
            );
        }

        System.out.println(border);
    }

    // Optional String input
    private String promptOptionalString(String label, String currentValue) {
        System.out.print(
                label + " [" + currentValue + "] (Enter to keep): "
        );

        String input = scanner.nextLine().trim();

        return input.isEmpty() ? currentValue : input;
    }

    // Optional integer input
    private int promptOptionalInt(String label, int currentValue) {
        while (true) {
            System.out.print(
                    label + " [" + currentValue + "] (Enter to keep): "
            );

            String input = scanner.nextLine().trim();

            if (input.isEmpty()) {
                return currentValue;
            }

            try {
                return Integer.parseInt(input);
            } catch (NumberFormatException e) {
                System.out.println(
                        "Invalid input. Enter a valid number or press Enter to keep ["
                                + currentValue + "]."
                );
            }
        }
    }

    // Truncate long text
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

    // Pause menu
    private void pressEnterToContinue() {
        System.out.print("\nPress Enter to continue...");
        scanner.nextLine();
    }

    // Integer input validation
    private int promptForInt(String promptMessage) {
        while (true) {
            System.out.print(promptMessage);

            String input = scanner.nextLine().trim();

            try {
                return Integer.parseInt(input);
            } catch (NumberFormatException e) {
                System.out.println(
                        "Invalid input. Please enter a valid number."
                );
            }
        }
    }
}
