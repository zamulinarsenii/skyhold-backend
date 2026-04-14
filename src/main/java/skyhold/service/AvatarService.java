package skyhold.service;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import skyhold.dal.UserAvatarRepository;
import skyhold.exeption.ConditionsNotMetException;
import skyhold.exeption.NotFoundException;
import skyhold.model.User;
import skyhold.model.UserAvatar;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AvatarService {
    private final UserAvatarRepository avatarRepository;
    private final UserService userService;
    @Value("${app.avatars.dir:uploads/avatars}")
    private String avatarsDir;

    @Transactional
    public void uploadAvatar(String token, MultipartFile file) {
        User user = userService.findByToken(token);

        if (file.isEmpty()) {
            throw new ConditionsNotMetException("Файл не загружен");
        }
        String contentType = file.getContentType();
        if (contentType == null || !contentType.startsWith("image/")) {
            throw new ConditionsNotMetException("Допустимы только изображения");
        }

        Path uploadPath = Paths.get(avatarsDir).toAbsolutePath().normalize();
        try {
            Files.createDirectories(uploadPath);
        } catch (IOException e) {
            throw new RuntimeException("Не удалось создать директорию для аватаров", e);
        }

        String originalName = file.getOriginalFilename();
        String extension = "";
        if (originalName != null && originalName.contains(".")) {
            extension = originalName.substring(originalName.lastIndexOf("."));
        }
        String fileName = user.getId() + "_" + UUID.randomUUID() + extension;
        Path tempFile = uploadPath.resolve(fileName + ".tmp");
        Path finalFile = uploadPath.resolve(fileName);

        try {
            // 1. Сохраняем во временный файл

            try (InputStream is = file.getInputStream()) {
                Files.copy(is, tempFile, StandardCopyOption.REPLACE_EXISTING);
            }

            // 2. Удаляем старый аватар (если есть)
            Optional<UserAvatar> existing = avatarRepository.findByUserId(user.getId());
            if (existing.isPresent()) {
                deleteFile(existing.get().getFilePath());
                avatarRepository.deleteByUserId(user.getId());
            }

            // 3. Перемещаем временный файл в конечный
            Files.move(tempFile, finalFile, StandardCopyOption.REPLACE_EXISTING);

            // 4. Сохраняем запись в БД
            UserAvatar avatar = new UserAvatar();
            avatar.setUserId(user.getId());
            avatar.setFilePath(finalFile.toString());
            avatar.setOriginalName(originalName);
            avatar.onCreate();
            avatarRepository.save(avatar);
        } catch (IOException e) {
            e.printStackTrace();
            // Чистим временный файл при ошибке
            try {
                Files.deleteIfExists(tempFile);
            } catch (IOException ignored) {}
            throw new RuntimeException("Ошибка сохранения аватара", e);
        }
    }

    // Получение аватара как Resource (если не найден – бросаем NotFoundException)
    public Resource getAvatarResource(String token) {
        User user = userService.findByToken(token);
        Path path = getAvatarPath(user.getId())
                .orElseThrow(() -> new NotFoundException("Аватар не найден"));
        return new FileSystemResource(path);
    }
    public Resource getAvatarByIdResource(String token, Long id) {
        User user = userService.findByToken(token);
        Path path = getAvatarPath(id)
                .orElseThrow(() -> new NotFoundException("Аватар не найден"));
        return new FileSystemResource(path);
    }
    // Вспомогательный метод – возвращает Path, если существует
    private Optional<Path> getAvatarPath(Long userId) {
        return avatarRepository.findByUserId(userId)
                .map(avatar -> Path.of(avatar.getFilePath()))
                .filter(Files::exists);
    }

    // Удаление аватара
    @Transactional
    public void deleteAvatar(String token) {
        User user = userService.findByToken(token);
        Optional<UserAvatar> avatarOpt = avatarRepository.findByUserId(user.getId());
        if (avatarOpt.isPresent()) {
            deleteFile(avatarOpt.get().getFilePath());
            avatarRepository.deleteByUserId(user.getId());
        } else {
            throw new NotFoundException("Аватар не найден");
        }
    }

    private void deleteFile(String filePath) {
        try {
            Files.deleteIfExists(Path.of(filePath));
        } catch (IOException e) {
            // Логируем, но не прерываем (файл мог уже быть удалён)
            e.printStackTrace();
        }
    }
}