package skyhold.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import skyhold.dto.images.PageResponse;
import skyhold.model.Image;
import skyhold.model.ImageDetails;
import skyhold.service.ImagesService;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/images")
public class ImagesController {

    private final ImagesService imagesService;

    @PostMapping("/upload")
    @ResponseStatus(HttpStatus.CREATED)
    public ResponseEntity<?> uploadImages(@RequestHeader("Authorization") String authHeader,
                                          @RequestParam(value = "files", required = false) MultipartFile[] files) {
        String token = authHeader.replace("Bearer ", "");
        List<Image> saved = imagesService.uploadImages(token, files);
        return ResponseEntity.ok("Успешно загружено изображений: " + saved.size());
    }

    @GetMapping
    public ResponseEntity<PageResponse<Image>> getUserImages(
            @RequestHeader("Authorization") String authHeader,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {

        String token = authHeader.replace("Bearer ", "");
        PageResponse<Image> pageResponse = imagesService.getUserImages(token, page, size);
        return ResponseEntity.ok(pageResponse);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Resource> getImage(@PathVariable Long id,
                                             @RequestHeader("Authorization") String authHeader) {
        String token = authHeader.replace("Bearer ", "");
        Image image = imagesService.getImageById(token, id);

        Path filePath = Paths.get(image.getFilePath());
        Resource resource = new FileSystemResource(filePath);

        String contentType;
        try {
            contentType = Files.probeContentType(filePath);
        } catch (IOException e) {
            contentType = "application/octet-stream";
        }

        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(contentType))
                .body(resource);
    }

    @GetMapping("/{id}/details")
    public ResponseEntity<ImageDetails> getImageDetails(@PathVariable Long id,
                                                        @RequestHeader("Authorization") String authHeader) {
        String token = authHeader.replace("Bearer ", "");
        ImageDetails details = imagesService.getImageDetails(token, id);
        return ResponseEntity.ok(details);
    }

    @PostMapping("/{id}/favorite")
    public ResponseEntity<Boolean> setImageFavorite(@PathVariable Long id,
                                                    @RequestHeader("Authorization") String authHeader) {
        String token = authHeader.replace("Bearer ", "");
        Boolean favorite = imagesService.setImageFavorite(token, id);
        return ResponseEntity.ok(favorite);
    }

    @GetMapping("/favorite")
    public ResponseEntity<PageResponse<Image>> getFavoriteImages(
            @RequestHeader("Authorization") String authHeader,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {

        String token = authHeader.replace("Bearer ", "");
        PageResponse<Image> pageResponse = imagesService.getFavoriteImages(token, page, size);
        return ResponseEntity.ok(pageResponse);
    }
    @GetMapping("/albums/{albumId}")
    @ResponseStatus(HttpStatus.OK)
    public PageResponse<Image> getImagesFromAlbumById(
            @PathVariable Long albumId,
            @RequestHeader("Authorization") String authHeader,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        String token = authHeader.replace("Bearer ", "");
        return imagesService.getImagesFromAlbumById(albumId, token, page, size);
    }
}