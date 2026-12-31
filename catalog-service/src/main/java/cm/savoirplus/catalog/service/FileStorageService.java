package cm.savoirplus.catalog.service;

import cm.savoirplus.catalog.exception.BadRequestException;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.Set;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

@Service
public class FileStorageService {

    private static final Set<String> ALLOWED_TYPES = Set.of("video", "thumbnail", "thumbnail_small");
    private final Path rootDir;

    public FileStorageService(@Value("${savoirplus.storage.root-dir:./uploads}") String rootDir) {
        this.rootDir = Paths.get(rootDir).toAbsolutePath().normalize();
    }

    public String store(MultipartFile file, String type) {
        if (file == null || file.isEmpty()) {
            throw new BadRequestException("Le fichier est vide.");
        }
        String normalizedType = type == null ? "video" : type.trim().toLowerCase();
        if (!ALLOWED_TYPES.contains(normalizedType)) {
            throw new BadRequestException("Type de fichier invalide : " + type);
        }

        String folder = "video".equals(normalizedType) ? "videos" : "images";
        String original = file.getOriginalFilename() != null ? file.getOriginalFilename() : "file";
        String ext = extractExtension(original);
        String filename = UUID.randomUUID() + ext;

        try {
            Path targetDir = rootDir.resolve(folder).normalize();
            Files.createDirectories(targetDir);
            Path targetFile = targetDir.resolve(filename).normalize();
            if (!targetFile.startsWith(targetDir)) {
                throw new BadRequestException("Nom de fichier invalide.");
            }
            Files.copy(file.getInputStream(), targetFile, StandardCopyOption.REPLACE_EXISTING);
            return folder + "/" + filename;
        } catch (IOException e) {
            throw new IllegalStateException("Impossible d'enregistrer le fichier.", e);
        }
    }

    public Path resolve(String relativePath) {
        Path resolved = rootDir.resolve(relativePath).normalize();
        if (!resolved.startsWith(rootDir)) {
            throw new BadRequestException("Chemin de fichier invalide.");
        }
        return resolved;
    }

    private String extractExtension(String filename) {
        int dot = filename.lastIndexOf('.');
        if (dot < 0 || dot == filename.length() - 1) {
            return "";
        }
        String ext = filename.substring(dot).toLowerCase();
        return ext.length() <= 10 ? ext : "";
    }
}

