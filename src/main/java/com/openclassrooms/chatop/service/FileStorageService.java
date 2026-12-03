package com.openclassrooms.chatop.service;

import com.openclassrooms.chatop.config.StorageProperties;
import com.openclassrooms.chatop.exception.InvalidImageException;
import com.openclassrooms.chatop.exception.StorageException;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

@Service
@RequiredArgsConstructor
public class FileStorageService {

    private static final Map<String, String> EXTENSIONS = Map.of(
            "image/jpeg", "jpg",
            "image/png", "png",
            "image/gif", "gif",
            "image/webp", "webp");

    private final StorageProperties properties;

    /**
     * Enregistre l'image sous un nom généré par le serveur et retourne son URL publique.
     * Le nom envoyé par le client n'est jamais utilisé, ce qui évite d'écrire hors du dossier de stockage.
     */
    public String store(MultipartFile picture) {
        if (picture == null || picture.isEmpty()) {
            throw new InvalidImageException("Picture is required");
        }
        String extension = EXTENSIONS.get(picture.getContentType());
        if (extension == null) {
            throw new InvalidImageException("Unsupported picture type: " + picture.getContentType());
        }

        String filename = UUID.randomUUID() + "." + extension;
        Path directory = properties.directory();
        try (InputStream content = picture.getInputStream()) {
            Files.createDirectories(directory);
            Files.copy(content, directory.resolve(filename));
        } catch (IOException e) {
            throw new StorageException("Could not store picture " + filename, e);
        }
        return properties.publicUrl() + "/" + filename;
    }
}
