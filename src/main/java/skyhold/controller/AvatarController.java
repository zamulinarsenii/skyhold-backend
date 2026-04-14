package skyhold.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import skyhold.service.AvatarService;

import java.io.IOException;
import java.nio.file.Files;

@RestController
@RequiredArgsConstructor
@RequestMapping("/avatar")
public class AvatarController {
    private final AvatarService avatarService;

    @PostMapping("/upload")
    @ResponseStatus(HttpStatus.CREATED)
    public ResponseEntity<?> uploadAvatar(@RequestHeader("Authorization") String authHeader,
                                          @RequestParam("file") MultipartFile file) {
        String token = authHeader.replace("Bearer ", "");
        avatarService.uploadAvatar(token, file);
        return ResponseEntity.ok("Аватар успешно загружен");
    }

    @GetMapping
    @ResponseStatus(HttpStatus.OK)
    public ResponseEntity<Resource> getAvatar(@RequestHeader("Authorization") String authHeader) {
        String token = authHeader.replace("Bearer ", "");
        Resource resource = avatarService.getAvatarResource(token);
        String contentType = determineContentType(resource);
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(contentType))
                .header(HttpHeaders.CONTENT_DISPOSITION, "inline")
                .body(resource);
    }

    @GetMapping("/{id}")
    @ResponseStatus(HttpStatus.OK)
    public ResponseEntity<Resource> getAvatarById(@RequestHeader("Authorization") String authHeader,
                                                  @PathVariable Long id) {
        String token = authHeader.replace("Bearer ", "");
        Resource resource = avatarService.getAvatarByIdResource(token, id);
        String contentType = determineContentType(resource);
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(contentType))
                .header(HttpHeaders.CONTENT_DISPOSITION, "inline")
                .body(resource);
    }

    // Удаление аватара
    @DeleteMapping
    public ResponseEntity<?> deleteAvatar(@RequestHeader("Authorization") String authHeader) {
        String token = authHeader.replace("Bearer ", "");
        avatarService.deleteAvatar(token);
        return ResponseEntity.ok("Аватар удалён");
    }

    // Вспомогательный метод для определения MIME-типа
    private String determineContentType(Resource resource) {
        try {
            return Files.probeContentType(resource.getFile().toPath());
        } catch (IOException e) {
            return "application/octet-stream";
        }
    }
}