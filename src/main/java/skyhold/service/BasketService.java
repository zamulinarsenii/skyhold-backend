package skyhold.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import skyhold.dal.BasketRepository;
import skyhold.dal.ImageRepository;
import skyhold.dto.images.PageResponse;
import skyhold.exeption.ConditionsNotMetException;
import skyhold.model.Image;
import skyhold.model.User;

import java.util.List;

@Service
@RequiredArgsConstructor
public class BasketService {
    private final BasketRepository basketRepository;
    private final UserService userService;
    private final ImagesService imagesService;
    private final ImageRepository imageRepository;
    @Transactional
    public void addImagesToBasket(String token, List<Long> imageIds) {
        User user = userService.findByToken(token);

        for (Long imageId : imageIds) {
            // Проверяем, что изображение принадлежит пользователю
            if (!basketRepository.doesImageBelongToUser(user.getId(),imageId)) {
                throw new ConditionsNotMetException("Изображение с id " + imageId + " не принадлежит пользователю");
            }
            basketRepository.addImageToBasket(user.getId(), imageId);
        }
    }
    @Transactional
    public PageResponse<Image> getImages(String token, int page, int size) {
        User user = userService.findByToken(token);

        int offset = page * size;
        List<Image> images = imageRepository.findBasketByUserIdPaginated(user.getId(), size, offset);
        int total = imageRepository.countBasketByUserId(user.getId());
        int totalPages = (int) Math.ceil((double) total / size);

        return new PageResponse<>(images, total, totalPages, page, size);
    }

    @Transactional
    public void deleteImages(String token, List<Long> imageIds) {
        User user = userService.findByToken(token);

        for (Long imageId : imageIds) {
            // Проверяем, что изображение принадлежит пользователю
            if (!basketRepository.doesImageBelongToUser(user.getId(),imageId)) {
                throw new ConditionsNotMetException("Изображение с id " + imageId + " не принадлежит пользователю");
            }
            imagesService.deleteImagePermanently(user.getId(),imageId);
        }
    }

    @Transactional
    public void restoreImages(String token, List<Long> imageIds) {
        User user = userService.findByToken(token);

        for (Long imageId : imageIds) {
            // Проверяем, что изображение принадлежит пользователю
            if (!basketRepository.doesImageBelongToUser(user.getId(),imageId)) {
                throw new ConditionsNotMetException("Изображение с id " + imageId + " не принадлежит пользователю");
            }
            basketRepository.restoreImageById(user.getId() ,imageId);
        }
    }
}
