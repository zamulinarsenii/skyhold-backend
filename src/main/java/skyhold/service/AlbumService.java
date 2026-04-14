package skyhold.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import skyhold.dal.AlbumRepository;
import skyhold.dal.ImageRepository;
import skyhold.dto.albums.AlbumCreateRequest;
import skyhold.dto.albums.AlbumDto;
import skyhold.dto.albums.AlbumResponse;
import skyhold.dto.albums.AlbumUpdateRequest;
import skyhold.exeption.ConditionsNotMetException;
import skyhold.exeption.NotFoundException;
import skyhold.model.Album;
import skyhold.model.Image;
import skyhold.model.User;

import java.util.List;

@Service
@RequiredArgsConstructor
public class AlbumService {

    private final AlbumRepository albumRepository;
    private final ImageRepository imageRepository;
    private final AccessService accessService;
    private final UserService userService;

    public AlbumResponse createAlbum(String token, AlbumCreateRequest request) {
        User user = userService.findByToken(token);

        if (albumRepository.existsByUserIdAndName(user.getId(), request.getName())) {
            throw new ConditionsNotMetException("Альбом с таким именем уже существует");
        }

        Album album = new Album();
        album.setName(request.getName());
        album.setUserId(user.getId());
        album.setVisibility(request.getVisibility() != null ? request.getVisibility() : "private");

        Album saved = albumRepository.save(album);
        return new AlbumResponse(saved.getId(), saved.getName(), saved.getVisibility());
    }

    public AlbumResponse updateAlbum(String token, Long albumId, AlbumUpdateRequest request) {
        User user = userService.findByToken(token);

        Album album = albumRepository.findById(albumId)
                .orElseThrow(() -> new NotFoundException("Альбом не найден"));

        if (!accessService.isOwner(album.getUserId(), user.getId())) {
            throw new NotFoundException("Альбом не найден");
        }

        if (request.getName().trim().length() == 0) {
            throw new ConditionsNotMetException("Название альбома не может быть пустым");
        }
        if (request.getVisibility().trim().length() == 0) {
            throw new ConditionsNotMetException("Видимость альбома обязательна");
        }

        album.setName(request.getName());
        album.setVisibility(request.getVisibility());

        albumRepository.update(album);
        return new AlbumResponse(album.getId(), album.getName(), album.getVisibility());
    }

    public void deleteAlbum(String token, Long albumId) {
        User user = userService.findByToken(token);

        Album album = albumRepository.findById(albumId)
                .orElseThrow(() -> new NotFoundException("Альбом не найден"));

        if (!accessService.isOwner(album.getUserId(), user.getId())) {
            throw new NotFoundException("Альбом не найден");
        }

        albumRepository.deleteById(albumId, user.getId());
    }

    @Transactional(readOnly = true)
    public List<AlbumDto> getAlbums(String token) {
        User user = userService.findByToken(token);
        return albumRepository.findAlbumsWithLastImageByUserId(user.getId());
    }

    @Transactional(readOnly = true)
    public List<AlbumDto> getProfileAlbums(String token, Long profileId) {
        User viewer = userService.findByToken(token);
        User profile = userService.findById(profileId);

        return albumRepository.findProfileAlbumsByUserId(profile.getId(), viewer.getId());
    }

    @Transactional(readOnly = true)
    public AlbumDto getAlbumById(String token, Long albumId) {
        User viewer = userService.findByToken(token);

        if (!accessService.canAccessAlbum(albumId, viewer.getId())) {
            throw new NotFoundException("Альбом не найден");
        }

        return albumRepository.findAlbumWithLastImageById(albumId, viewer.getId())
                .orElseThrow(() -> new NotFoundException("Альбом не найден"));
    }

    public void addImagesToAlbum(String token, Long albumId, List<Long> imageIds) {
        User user = userService.findByToken(token);

        Album album = albumRepository.findById(albumId)
                .orElseThrow(() -> new NotFoundException("Альбом не найден"));

        if (!accessService.canAccessAlbum(album.getId(), user.getId())) {
            throw new NotFoundException("Альбом не найден");
        }

        for (Long imageId : imageIds) {
            Image image = imageRepository.findById(imageId)
                    .orElseThrow(() -> new NotFoundException("Изображение с id " + imageId + " не найдено"));

            if (!image.getUserId().equals(user.getId())) {
                throw new ConditionsNotMetException("Изображение с id " + imageId + " не принадлежит пользователю");
            }

            albumRepository.addImageToAlbum(albumId, imageId);
        }
    }

    public void removeImagesFromAlbum(String token, Long albumId, List<Long> imageIds) {
        User user = userService.findByToken(token);

        Album album = albumRepository.findById(albumId)
                .orElseThrow(() -> new NotFoundException("Альбом не найден"));

        if (!accessService.canAccessAlbum(album.getId(), user.getId())) {
            throw new NotFoundException("Альбом не найден");
        }

        for (Long imageId : imageIds) {
            Image image = imageRepository.findById(imageId)
                    .orElseThrow(() -> new NotFoundException("Изображение с id " + imageId + " не найдено"));

            if (!image.getUserId().equals(user.getId())) {
                throw new ConditionsNotMetException("Изображение с id " + imageId + " не принадлежит пользователю");
            }

            albumRepository.removeImagesFromAlbum(albumId, imageId);
        }
    }
}