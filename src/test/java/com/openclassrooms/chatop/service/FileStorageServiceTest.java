package com.openclassrooms.chatop.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.openclassrooms.chatop.config.StorageProperties;
import com.openclassrooms.chatop.exception.InvalidImageException;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.mock.web.MockMultipartFile;

class FileStorageServiceTest {

    private static final String PUBLIC_URL = "http://localhost:3001/uploads";

    @TempDir
    private Path directory;

    private FileStorageService storageService;

    @BeforeEach
    void setUp() {
        storageService = new FileStorageService(new StorageProperties(directory.resolve("images"), PUBLIC_URL));
    }

    @Test
    void storeSavesTheFileAndReturnsItsPublicUrl() throws IOException {
        byte[] content = {1, 2, 3};

        String url = storageService.store(new MockMultipartFile("picture", "house.png", "image/png", content));

        assertThat(url).startsWith(PUBLIC_URL + "/").endsWith(".png");
        String filename = url.substring(url.lastIndexOf('/') + 1);
        assertThat(Files.readAllBytes(directory.resolve("images").resolve(filename))).isEqualTo(content);
    }

    @Test
    void storeNeverUsesTheNameSentByTheClient() throws IOException {
        String url = storageService.store(
                new MockMultipartFile("picture", "../../evil.png", "image/png", new byte[] {1}));

        assertThat(url).doesNotContain("evil");
        try (var files = Files.list(directory.resolve("images"))) {
            assertThat(files).hasSize(1);
        }
        assertThat(directory.resolve("evil.png")).doesNotExist();
    }

    @Test
    void storeGivesADifferentNameToEachFile() {
        MockMultipartFile picture = new MockMultipartFile("picture", "a.jpg", "image/jpeg", new byte[] {1});

        assertThat(storageService.store(picture)).isNotEqualTo(storageService.store(picture));
    }

    @Test
    void storeRejectsMissingPicture() {
        assertThatThrownBy(() -> storageService.store(null)).isInstanceOf(InvalidImageException.class);
    }

    @Test
    void storeRejectsEmptyPicture() {
        MockMultipartFile empty = new MockMultipartFile("picture", "a.png", "image/png", new byte[0]);

        assertThatThrownBy(() -> storageService.store(empty)).isInstanceOf(InvalidImageException.class);
    }

    @Test
    void storeRejectsNonImageFile() {
        MockMultipartFile script = new MockMultipartFile("picture", "a.html", "text/html", "<script>".getBytes());

        assertThatThrownBy(() -> storageService.store(script)).isInstanceOf(InvalidImageException.class);
    }
}
