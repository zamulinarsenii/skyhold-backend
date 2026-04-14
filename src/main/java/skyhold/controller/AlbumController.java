package skyhold.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import skyhold.dto.albums.*;
import skyhold.dto.images.PageResponse;
import skyhold.model.Image;
import skyhold.service.AlbumService;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/albums")
public class AlbumController {

    private final AlbumService albumService;

    @GetMapping
    @ResponseStatus(HttpStatus.OK)
    public List<AlbumDto> getUserAlbums(@RequestHeader("Authorization") String authHeader) {
        String token = authHeader.replace("Bearer ", "");
        return albumService.getAlbums(token);
    }

    @GetMapping("/public")
    @ResponseStatus(HttpStatus.OK)
    public List<AlbumDto> getUserPublicAlbums(@RequestHeader("Authorization") String authHeader, @RequestParam Long profileId) {
        String token = authHeader.replace("Bearer ", "");
        return albumService.getProfileAlbums(token, profileId);
    }


    // Получить конкретный альбом по id
    @GetMapping("/{id}")
    @ResponseStatus(HttpStatus.OK)
    public AlbumDto getAlbumById(@PathVariable Long id,
                                 @RequestHeader("Authorization") String authHeader) {
        String token = authHeader.replace("Bearer ", "");
        return albumService.getAlbumById(token, id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public AlbumResponse createAlbum(@RequestHeader("Authorization") String authHeader,
                                     @RequestBody AlbumCreateRequest request) {
        String token = authHeader.replace("Bearer ", "");
        return albumService.createAlbum(token, request);
    }

    @PutMapping("/{id}")
    @ResponseStatus(HttpStatus.OK)
    public AlbumResponse updateAlbum(@PathVariable Long id,
                                     @RequestHeader("Authorization") String authHeader,
                                     @RequestBody AlbumUpdateRequest request) {
        String token = authHeader.replace("Bearer ", "");
        return albumService.updateAlbum(token, id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public ResponseEntity<Void> deleteAlbum(@RequestHeader("Authorization") String authHeader,
                                            @PathVariable Long id) {

        String token = authHeader.replace("Bearer ", "");
        albumService.deleteAlbum(token, id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{id}/images")
    public ResponseEntity<Void> addImagesToAlbum(@RequestHeader("Authorization") String authHeader,
                                                 @PathVariable Long id,
                                                 @RequestBody List<Long> request) {
        String token = authHeader.replace("Bearer ", "");
        albumService.addImagesToAlbum(token, id, request);
        return ResponseEntity.ok().build();
    }

    @DeleteMapping("/{id}/images")
    public ResponseEntity<Void> removeImagesFromAlbum(@RequestHeader("Authorization") String authHeader,
                                                      @PathVariable Long id,
                                                      @RequestBody List<Long> request) {
        String token = authHeader.replace("Bearer ", "");
        albumService.removeImagesFromAlbum(token, id, request);
        return ResponseEntity.ok().build();
    }
}