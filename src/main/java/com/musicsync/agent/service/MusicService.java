package com.musicsync.agent.service;

import com.musicsync.agent.model.FileInfo;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.nio.file.*;
import java.nio.file.attribute.BasicFileAttributes;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.List;

public class MusicService {
    private static final Logger log = LoggerFactory.getLogger(MusicService.class);
    private final Path musicFolder;

    private static final List<String> SUPPORTED_EXTENSIONS = List.of("flac", "mp3", "wav", "m4a", "ogg");

    public MusicService(String folderPath) {
        this.musicFolder = Paths.get(folderPath);
        if (!Files.exists(this.musicFolder)) {
            log.warn("Папка музыки не найдена! Путь: {}", folderPath);
        }
        log.info("MusicService initialized with folder: {}", folderPath);
    }

    public List<FileInfo> scanFiles() {
        List<FileInfo> files = new ArrayList<>();

        if (!Files.exists(musicFolder)) {
            return files;
        }

        long startTime = System.currentTimeMillis();

        try {
            Files.walkFileTree(musicFolder, new SimpleFileVisitor<>() {
                @Override
                public FileVisitResult visitFile(Path file, BasicFileAttributes attrs) {
                    String fileName = file.getFileName().toString().toLowerCase();

                    boolean isSupported = SUPPORTED_EXTENSIONS.stream()
                            .anyMatch(ext -> fileName.endsWith("." + ext));

                    if (isSupported) {
                        String relativePath = musicFolder.relativize(file).toString();

                        // Считаем хэш
                        String hash = calculateMd5(file);

                        files.add(new FileInfo(
                                file.getFileName().toString(),
                                relativePath,
                                attrs.size(),
                                hash,
                                attrs.lastModifiedTime().toMillis()
                        ));
                    }
                    return FileVisitResult.CONTINUE;
                }
            });
            long duration = System.currentTimeMillis() - startTime;
            log.info("Scanned {} music files in {} ms", files.size(), duration);
        } catch (IOException e) {
            log.error("Error scanning music folder", e);
        }

        return files;
    }

    // Метод для расчёта MD5 хэша
    private String calculateMd5(Path file) {
        try {
            MessageDigest md = MessageDigest.getInstance("MD5");
            byte[] fileBytes = Files.readAllBytes(file);
            byte[] hashBytes = md.digest(fileBytes);

            // Преобразуем байты в hex-строку
            StringBuilder sb = new StringBuilder();
            for (byte b : hashBytes) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        } catch (NoSuchAlgorithmException | IOException e) {
            log.error("Error calculating hash for {}", file, e);
            return "error";
        }
    }

    public Path getMusicFolder() {
        return musicFolder;
    }
}