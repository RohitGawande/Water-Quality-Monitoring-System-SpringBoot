package com.wqms.service;

import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.UUID;
import javax.imageio.ImageIO;
import javax.imageio.ImageReader;
import javax.imageio.stream.ImageInputStream;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

@Service
public class UploadStorage {
    private final Path uploadDirectory;
    public UploadStorage(@Value("${app.upload-dir:uploads}") String uploadDirectory) {
        this.uploadDirectory = Path.of(uploadDirectory).toAbsolutePath().normalize();
    }
    public String saveImage(MultipartFile image) throws IOException {
        if (image == null || image.isEmpty()) return null;
        if (image.getSize() > 5L * 1024 * 1024) throw new IllegalArgumentException("Image must be 5 MB or smaller.");
        try (var input = image.getInputStream(); ImageInputStream stream = ImageIO.createImageInputStream(input)) {
            if (stream == null) throw new IllegalArgumentException("Invalid image.");
            var readers = ImageIO.getImageReaders(stream);
            if (!readers.hasNext()) throw new IllegalArgumentException("Only genuine JPEG and PNG images are allowed.");
            ImageReader reader = readers.next();
            try {
                String format = reader.getFormatName();
                boolean png = "png".equalsIgnoreCase(format);
                if (!png && !"jpeg".equalsIgnoreCase(format)) throw new IllegalArgumentException("Only JPEG and PNG images are allowed.");
                reader.setInput(stream, true, true);
                if ((long) reader.getWidth(0) * reader.getHeight(0) > 12_000_000) throw new IllegalArgumentException("Image exceeds 12 megapixels.");
                BufferedImage decoded = reader.read(0);
                Files.createDirectories(uploadDirectory);
                String fileName = UUID.randomUUID() + (png ? ".png" : ".jpg");
                Path target = uploadDirectory.resolve(fileName);
                try {
                    if (!ImageIO.write(decoded, png ? "png" : "jpeg", target.toFile())) throw new IOException("Image encoder unavailable");
                } catch (IOException | RuntimeException failure) {
                    Files.deleteIfExists(target);
                    throw failure;
                }
                return fileName;
            } finally { reader.dispose(); }
        }
    }
    public Path resolveImage(String stored) {
        if (stored == null) return null;
        String file = stored.startsWith("/uploads/") ? stored.substring(9) : stored;
        if (!file.matches("[a-zA-Z0-9_-]+\\.(?i:png|jpg|jpeg)")) return null;
        Path path = uploadDirectory.resolve(file).normalize();
        return Files.isRegularFile(path, java.nio.file.LinkOption.NOFOLLOW_LINKS) ? path : null;
    }
    public void deleteImage(String stored) {
        Path path = resolveImage(stored);
        if (path != null) {
            try { Files.deleteIfExists(path); }
            catch (IOException e) { org.slf4j.LoggerFactory.getLogger(UploadStorage.class).warn("Could not remove unused image", e); }
        }
    }
}
