package cm.savoirplus.catalog.controller;

import cm.savoirplus.catalog.service.FileStorageService;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.support.ResourceRegion;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.MediaTypeFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/catalog/files")
public class FileController {

    private final FileStorageService fileStorageService;

    public FileController(FileStorageService fileStorageService) {
        this.fileStorageService = fileStorageService;
    }

    @PostMapping(value = "/upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public Map<String, String> upload(
            @RequestParam("file") MultipartFile file,
            @RequestParam(value = "type", defaultValue = "video") String type) {
        String path = fileStorageService.store(file, type);
        return Map.of("path", path);
    }

    @GetMapping(value = "/{folder}/{filename:[^/]+}", produces = MediaType.ALL_VALUE)
    public ResponseEntity<?> serve(
            @PathVariable String folder,
            @PathVariable String filename,
            @RequestHeader(value = "Range", required = false) String rangeHeader) throws IOException {

        Path path = fileStorageService.resolve(folder + "/" + filename);
        if (!Files.exists(path) || !Files.isReadable(path)) {
            return ResponseEntity.notFound().build();
        }


        long fileSize = Files.size(path);
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(resolveMediaType(path, filename));
        headers.setContentDispositionFormData("inline", filename);
        headers.set(HttpHeaders.ACCEPT_RANGES, "bytes");

        if (fileSize == 0) {
            headers.setContentLength(0);
            return new ResponseEntity<>(new ResourceRegion(new FileSystemResource(path), 0, 0), headers, HttpStatus.OK);
        }

        if (rangeHeader == null || rangeHeader.isBlank()) {
            headers.setContentLength(fileSize);
            return new ResponseEntity<>(new ResourceRegion(new FileSystemResource(path), 0, fileSize), headers, HttpStatus.OK);
        }

        long start;
        long end;
        try {
            String range = rangeHeader.trim();
            if (!range.toLowerCase().startsWith("bytes=") || range.contains(",")) {
                return requestedRangeNotSatisfiable(headers, fileSize);
            }

            String spec = range.substring(6).trim();
            int separator = spec.indexOf('-');
            if (separator < 0) {
                return requestedRangeNotSatisfiable(headers, fileSize);
            }

            String startText = spec.substring(0, separator).trim();
            String endText = spec.substring(separator + 1).trim();
            if (startText.isEmpty()) {
                long suffix = Long.parseLong(endText);
                if (suffix <= 0) {
                    return requestedRangeNotSatisfiable(headers, fileSize);
                }
                start = Math.max(0, fileSize - suffix);
                end = fileSize - 1;
            } else {
                start = Long.parseLong(startText);
                if (start < 0 || start >= fileSize) {
                    return requestedRangeNotSatisfiable(headers, fileSize);
                }
                end = endText.isEmpty()
                        ? fileSize - 1
                        : Math.min(Long.parseLong(endText), fileSize - 1);
                if (end < start) {
                    return requestedRangeNotSatisfiable(headers, fileSize);
                }
            }
        } catch (NumberFormatException | NullPointerException ex) {
            return requestedRangeNotSatisfiable(headers, fileSize);
        }

        long contentLength = end - start + 1;
        headers.setContentLength(contentLength);
        headers.set(HttpHeaders.CONTENT_RANGE, "bytes " + start + "-" + end + "/" + fileSize);

        return new ResponseEntity<>(new ResourceRegion(new FileSystemResource(path), start, contentLength), headers, HttpStatus.PARTIAL_CONTENT);
    }

    private ResponseEntity<?> requestedRangeNotSatisfiable(HttpHeaders headers, long fileSize) {
        headers.set(HttpHeaders.CONTENT_RANGE, "bytes */" + fileSize);
        headers.setContentLength(0);
        return new ResponseEntity<>(headers, HttpStatus.REQUESTED_RANGE_NOT_SATISFIABLE);
    }

    private MediaType resolveMediaType(Path path, String filename) {
        String lower = filename.toLowerCase(java.util.Locale.ROOT);
        if (lower.endsWith(".mp4")) return MediaType.valueOf("video/mp4");
        if (lower.endsWith(".webm")) return MediaType.valueOf("video/webm");
        if (lower.endsWith(".mov")) return MediaType.valueOf("video/quicktime");
        if (lower.endsWith(".avi")) return MediaType.valueOf("video/x-msvideo");
        if (lower.endsWith(".mkv")) return MediaType.valueOf("video/x-matroska");
        if (lower.endsWith(".jpg") || lower.endsWith(".jpeg")) return MediaType.IMAGE_JPEG;
        if (lower.endsWith(".png")) return MediaType.IMAGE_PNG;
        if (lower.endsWith(".gif")) return MediaType.IMAGE_GIF;
        if (lower.endsWith(".webp")) return MediaType.valueOf("image/webp");
        if (lower.endsWith(".pdf")) return MediaType.APPLICATION_PDF;
        if (lower.endsWith(".json")) return MediaType.APPLICATION_JSON;
        if (lower.endsWith(".txt")) return MediaType.TEXT_PLAIN;
        if (lower.endsWith(".html")) return MediaType.TEXT_HTML;
        if (lower.endsWith(".css")) return MediaType.valueOf("text/css");
        if (lower.endsWith(".js")) return MediaType.valueOf("text/javascript");
        if (lower.endsWith(".xml")) return MediaType.APPLICATION_XML;
        try {
            String detected = Files.probeContentType(path);
            if (detected != null) {
                try {
                    return MediaType.parseMediaType(detected);
                } catch (IllegalArgumentException ignored) {
                }
            }
        } catch (IOException ignored) {
        }
        return MediaType.APPLICATION_OCTET_STREAM;

        
    }
}

