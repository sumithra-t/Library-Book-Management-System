package com.codegnan.app.service;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.List;

/**
 * Handles UTF-8 file creation, reading, and atomic temp-file writes under the data directory.
 */
public class FileManager {

    private static final String DATA_FOLDER = "data";
    private static final String MEMBERS_FILE = "members.txt";
    private static final String BOOKS_FILE = "books.txt";
    private static final String LOANS_FILE = "loans.txt";
    private static final String REPORT_FILE = "report.txt";

    public static boolean createDataFolder() {
        try {
            Files.createDirectories(Paths.get(DATA_FOLDER));
            System.out.println("Data folder ready.");
            return true;
        } catch (IOException e) {
            System.out.println("Error creating data folder: " + e.getMessage());
            return false;
        }
    }

    public static List<String> loadMembers() throws IOException {
        return readFile(MEMBERS_FILE);
    }

    public static boolean saveMembers(List<String> data) {
        return saveFile(MEMBERS_FILE, data);
    }

    public static List<String> loadBooks() throws IOException {
        return readFile(BOOKS_FILE);
    }

    public static boolean saveBooks(List<String> data) {
        return saveFile(BOOKS_FILE, data);
    }

    public static List<String> loadLoans() throws IOException {
        return readFile(LOANS_FILE);
    }

    public static boolean saveLoans(List<String> data) {
        return saveFile(LOANS_FILE, data);
    }

    public static boolean saveReport(List<String> data) {
        return saveFile(REPORT_FILE, data);
    }

    public static boolean saveFile(String fileName, List<String> data) {
        Path dataDir = Paths.get(DATA_FOLDER);
        Path filePath = dataDir.resolve(fileName);
        Path tempPath = dataDir.resolve(fileName + ".tmp");

        try {
            Files.createDirectories(dataDir);

            try (BufferedWriter writer = Files.newBufferedWriter(
                    tempPath,
                    StandardCharsets.UTF_8,
                    StandardOpenOption.CREATE,
                    StandardOpenOption.TRUNCATE_EXISTING
            )) {
                for (String line : data) {
                    writer.write(line);
                    writer.newLine();
                }
            }

            try {
                Files.move(
                        tempPath,
                        filePath,
                        StandardCopyOption.ATOMIC_MOVE,
                        StandardCopyOption.REPLACE_EXISTING
                );
            } catch (IOException e) {
                Files.move(
                        tempPath,
                        filePath,
                        StandardCopyOption.REPLACE_EXISTING
                );
            }

            return true;
        } catch (IOException e) {
            System.out.println("Error saving " + fileName + ": " + e.getMessage());
            try {
                Files.deleteIfExists(tempPath);
            } catch (IOException ex) {
                System.out.println("Temporary file cleanup failed: " + ex.getMessage());
            }
            return false;
        }
    }

    public static List<String> readFile(String fileName) throws IOException {
        Path filePath = Paths.get(DATA_FOLDER, fileName);

        if (!Files.exists(filePath)) {
            return List.of();
        }

        List<String> lines = new ArrayList<>();
        try (BufferedReader reader = Files.newBufferedReader(filePath, StandardCharsets.UTF_8)) {
            String line;
            while ((line = reader.readLine()) != null) {
                lines.add(line);
            }
        } catch (IOException e) {
            throw new IOException("Cannot read " + fileName + ": " + e.getMessage(), e);
        }
        return lines;
    }
}
