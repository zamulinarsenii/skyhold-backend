package skyhold.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import skyhold.dto.sharedAlbum.SharedAlbumCreateRequest;
import skyhold.dto.sharedAlbum.SharedAlbumDto;
import skyhold.dto.sharedAlbum.SharedAlbumResponse;
import skyhold.dto.sharedAlbum.SharedAlbumUpdateRequest;
import skyhold.service.SharedAlbumService;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/shared-albums")
public class SharedAlbumController {
    private final SharedAlbumService sharedAlbumService;
    @GetMapping
    @ResponseStatus(HttpStatus.OK)
    public List<SharedAlbumDto> getSharedAlbums(@RequestHeader("Authorization") String authHeader) {
        String token = authHeader.replace("Bearer ", "");
        return sharedAlbumService.getSharedAlbums(token);
    }
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public SharedAlbumResponse createSharedAlbums(@RequestHeader("Authorization") String authHeader,
                                                  @RequestBody SharedAlbumCreateRequest request) {
        String token = authHeader.replace("Bearer ", "");

        return sharedAlbumService.createSharedAlbums(token, request);
    }

    @GetMapping("/{id}")
    @ResponseStatus(HttpStatus.OK)
    public SharedAlbumDto getSharedAlbumById(@RequestHeader("Authorization") String authHeader,
                                             @PathVariable Long id) {
        String token = authHeader.replace("Bearer ", "");
        return sharedAlbumService.getSharedAlbumById(token, id);
    }
    @PutMapping("/{id}")
    @ResponseStatus(HttpStatus.OK)
    public void updateAlbum(@PathVariable Long id,
                            @RequestHeader("Authorization") String authHeader,
                            @RequestBody SharedAlbumUpdateRequest request) {
        String token = authHeader.replace("Bearer ", "");
        sharedAlbumService.updateSharedAlbum(token, id, request);
    }
}
