package com.scenery.service;

import net.coobird.thumbnailator.Thumbnails;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.UUID;

@Service
public class FileStorageService {

    @Value("${file.upload.path}")
    private String uploadPath;

    @Value("${file.upload.original-dir}")
    private String originalDir;

    @Value("${file.upload.thumb-dir}")
    private String thumbDir;

    @Value("${file.upload.thumb-width}")
    private int thumbWidth;

    @Value("${file.upload.thumb-height}")
    private int thumbHeight;

    public String saveOriginal(MultipartFile file) throws IOException {
        Path originalPath = Paths.get(uploadPath, originalDir);
        Files.createDirectories(originalPath);

        String filename = UUID.randomUUID().toString() + "_" +
                (file.getOriginalFilename() != null ? file.getOriginalFilename() : "image.jpg");
        Path dest = originalPath.resolve(filename);
        Files.copy(file.getInputStream(), dest);
        return "/uploads/original/" + filename;
    }

    public String saveThumbnail(MultipartFile file) throws IOException {
        Path thumbPath = Paths.get(uploadPath, thumbDir);
        Files.createDirectories(thumbPath);

        String filename = UUID.randomUUID().toString() + "_" +
                (file.getOriginalFilename() != null ? file.getOriginalFilename() : "image.jpg");
        File dest = thumbPath.resolve(filename).toFile();

        Thumbnails.of(file.getInputStream())
                .size(thumbWidth, thumbHeight)
                .keepAspectRatio(true)
                .toFile(dest);
        return "/uploads/thumbnail/" + filename;
    }

    public boolean deleteFile(String url) {
        if (url == null || !url.startsWith("/uploads/")) return false;
        Path file = Paths.get(uploadPath, url.replace("/uploads/", ""));
        try {
            return Files.deleteIfExists(file);
        } catch (IOException e) {
            return false;
        }
    }
}
