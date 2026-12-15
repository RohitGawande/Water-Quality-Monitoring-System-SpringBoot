package com.wqms.service;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.nio.file.Path;
import javax.imageio.ImageIO;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.mock.web.MockMultipartFile;
import static org.junit.jupiter.api.Assertions.*;
class UploadStorageTest {
    @TempDir Path folder;
    @Test void fakePngRejected() {
        UploadStorage storage = new UploadStorage(folder.toString());
        var file = new MockMultipartFile("image", "fake.png", "image/png", "not an image".getBytes());
        assertThrows(IllegalArgumentException.class, () -> storage.saveImage(file));
    }
    @Test void validImageStoredAndRemoved() throws Exception {
        UploadStorage storage = new UploadStorage(folder.toString());
        var bytes = new ByteArrayOutputStream();
        ImageIO.write(new BufferedImage(8, 8, BufferedImage.TYPE_INT_RGB), "png", bytes);
        String name = storage.saveImage(new MockMultipartFile("image", "test.png", "image/png", bytes.toByteArray()));
        assertNotNull(storage.resolveImage(name));
        assertNull(storage.resolveImage("../test.png"));
        storage.deleteImage(name);
        assertNull(storage.resolveImage(name));
    }
}
