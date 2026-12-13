package com.codegnan.app.service;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.nio.file.StandardOpenOption;
import java.util.List;

/**
 * Handles UTF-8 file creation, reading, and atomic temp-file writes under the data directory.
 */
public class FileManager {

    private static final String DATA_FOLDER = "data";

    public static void createDataFolder() {
        try {
            Files.createDirectories(Paths.get(DATA_FOLDER));
            System.out.println("Data folder ready.");
        } catch (IOException e) {
            System.out.println("Error creating data folder: " + e.getMessage());
        }
    }

    public static boolean saveFile(String fileName, List<String> data) {
        Path filePath = Paths.get(DATA_FOLDER, fileName);
        Path tempPath = Paths.get(DATA_FOLDER, fileName + ".tmp");

        try {
            Files.createDirectories(Paths.get(DATA_FOLDER));

            Files.write(
                    tempPath,
                    data,
                    StandardCharsets.UTF_8,
                    StandardOpenOption.CREATE,
                    StandardOpenOption.TRUNCATE_EXISTING
            );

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

            System.out.println(fileName + " saved successfully.");
            return true;
        } catch (IOException e) {
            System.out.println("Error saving " + fileName + ": " + e.getMessage());
            try {
                Files.deleteIfExists(tempPath);
            } catch (IOException ex) {
                System.out.println("Temporary file cleanup failed.");
            }
            return false;
        }
    }

    public static List<String> readFile(String fileName) throws IOException {
        Path filePath = Paths.get(DATA_FOLDER, fileName);

        if (!Files.exists(filePath)) {
            return List.of();
        }

        return Files.readAllLines(filePath, StandardCharsets.UTF_8);
    }
}
