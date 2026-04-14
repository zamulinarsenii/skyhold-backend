package skyhold.service;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import skyhold.dal.AlbumRepository;
import skyhold.dal.FavoriteRepository;
import skyhold.dal.ImageDetailsRepository;
import skyhold.dal.ImageRepository;
import skyhold.dto.images.PageResponse;
import skyhold.exeption.ConditionsNotMetException;
import skyhold.exeption.NotFoundException;
import skyhold.model.Album;
import skyhold.model.Image;
import skyhold.model.ImageDetails;
import skyhold.model.User;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ImagesService {

    private final UserService userService;
    private final ImageRepository imageRepository;
    private final ImageDetailsRepository imageDetailsRepository;
    private final FavoriteRepository favoriteRepository;
    private final AlbumRepository albumRepository;
    private final AccessService accessService;
    @Value("${app.images.dir:uploads/images}")
    private String imagesDir;

    @Transactional
    public List<Image> uploadImages(String token, MultipartFile[] files) {
        User user = userService.findByToken(token);

        if (files == null || files.length == 0) {
            throw new ConditionsNotMetException("Не передано ни одного файла");
        }

        Path uploadPath = Paths.get(imagesDir)
                .toAbsolutePath()
                .normalize()
                .resolve(String.valueOf(user.getId()));
        try {
            Files.createDirectories(uploadPath);
        } catch (IOException e) {
            throw new RuntimeException("Не удалось создать директорию для пользователя " + user.getId(), e);
        }

        List<Image> savedImages = new ArrayList<>();

        for (MultipartFile file : files) {
            if (file.isEmpty()) {
                throw new ConditionsNotMetException("Один из файлов пуст");
            }
            String contentType = file.getContentType();
            if (contentType == null || !contentType.startsWith("image/")) {
                throw new ConditionsNotMetException("Файл '" + file.getOriginalFilename() + "' не является изображением");
            }

            String originalName = file.getOriginalFilename();
            String extension = "";
            if (originalName != null && originalName.contains(".")) {
                extension = originalName.substring(originalName.lastIndexOf("."));
            }
            String fileName = user.getId() + "_" + UUID.randomUUID() + extension;
            Path tempFile = uploadPath.resolve(fileName + ".tmp");
            Path finalFile = uploadPath.resolve(fileName);

            try (InputStream is = file.getInputStream()) {
                // Сохраняем во временный файл
                Files.copy(is, tempFile, StandardCopyOption.REPLACE_EXISTING);
                // Перемещаем в конечный
                Files.move(tempFile, finalFile, StandardCopyOption.REPLACE_EXISTING);
            } catch (IOException e) {
                // Чистим временный файл при ошибке
                try {
                    Files.deleteIfExists(tempFile);
                } catch (IOException ignored) {
                }
                throw new RuntimeException("Ошибка сохранения файла: " + originalName, e);
            }

            // Создаём запись в БД
            Image image = new Image();
            image.setUserId(user.getId());
            image.setFilePath(finalFile.toString());
            image.setOriginalName(originalName);
            savedImages.add(imageRepository.save(image));
        }

        return savedImages;
    }

    public PageResponse<Image> getUserImages(String token, int page, int size) {
        User user = userService.findByToken(token);

        int offset = page * size;
        List<Image> images = imageRepository.findByUserIdPaginated(user.getId(), size, offset);
        int total = imageRepository.countByUserId(user.getId());
        int totalPages = (int) Math.ceil((double) total / size);

        return new PageResponse<>(images, total, totalPages, page, size);
    }

    public Image getImageById(String token, Long imageId) {
        User viewer = userService.findByToken(token);

        Image image = imageRepository.findById(imageId)
                .orElseThrow(() -> new NotFoundException("Изображение не найдено"));

        if(viewer.getId().equals(image.getUserId()))
            return image;

        if (!accessService.canAccessImage(image.getId(), viewer.getId())) {
            throw new NotFoundException("Изображение не найдено");
        }

        return image;
    }

    @Transactional(readOnly = true)
    public ImageDetails getImageDetails(String token, Long imageId) {
        User user = userService.findByToken(token);
        return imageDetailsRepository.findImageDetailsById(imageId, user.getId())
                .orElseThrow(() -> new NotFoundException("Изображение не найдено"));
    }


    public boolean setImageFavorite(String token, Long imageId) {
        User user = userService.findByToken(token);
        // Проверка, что изображение существует (опционально)
        Image image = imageRepository.findById(imageId)
                .orElseThrow(() -> new NotFoundException("Изображение с id " + imageId + " не найдено"));
        boolean currentlyFavorite = favoriteRepository.isFavorite(user.getId(), imageId);
        if (currentlyFavorite) {
            favoriteRepository.removeFavorite(user.getId(), imageId);
            return false;
        } else {
            favoriteRepository.addFavorite(user.getId(), imageId);
            return true;
        }
    }

    @Transactional
    public PageResponse<Image> getFavoriteImages(String token, int page, int size) {
        User user = userService.findByToken(token);

        int offset = page * size;
        List<Image> images = imageRepository.findFavoriteByUserIdPaginated(user.getId(), size, offset);
        int total = imageRepository.countFavoriteByUserId(user.getId());
        int totalPages = (int) Math.ceil((double) total / size);

        return new PageResponse<>(images, total, totalPages, page, size);
    }

    public void deleteImagePermanently(Long userId, Long imageId) {
        Image image = imageRepository.findById(imageId)
                .orElseThrow(() -> new NotFoundException("Изображение с id " + imageId + " не найдено"));
        if (!image.getUserId().equals(userId)) {
            throw new ConditionsNotMetException("Изображение не принадлежит пользователю");
        }
        // Удаляем физический файл
        Path filePath = Paths.get(image.getFilePath());
        try {
            Files.deleteIfExists(filePath);
        } catch (IOException e) {
            // Логируем ошибку, но не прерываем удаление записи из БД
            System.err.println("Не удалось удалить файл: " + filePath);
        }
        // Удаляем запись из БД (каскадно удалятся связи в избранном, корзине, альбомах)
        imageRepository.deleteById(imageId);
    }

    @Transactional(readOnly = true)
    public PageResponse<Image> getImagesFromAlbumById(Long albumId, String token, int page, int size) {
        User viewer = userService.findByToken(token);

        Album album = albumRepository.findById(albumId)
                .orElseThrow(() -> new NotFoundException("Альбом не найден"));

        if (!accessService.canAccessAlbum(album.getId(), viewer.getId())) {
            throw new NotFoundException("Альбом недоступен");
        }

        int offset = page * size;

        List<Image> images = imageRepository.findImagesByAlbumIdPaginated(album.getId(), viewer.getId(), size, offset);
        int total = imageRepository.countImagesByAlbumId(album.getId(), viewer.getId());

        int totalPages = (int) Math.ceil((double) total / size);

        return new PageResponse<>(images, total, totalPages, page, size);
    }
}