package skyhold.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import skyhold.dal.AlbumRepository;
import skyhold.dal.SharedAlbumRepository;
import skyhold.dto.albums.AlbumResponse;
import skyhold.dto.sharedAlbum.SharedAlbumCreateRequest;
import skyhold.dto.sharedAlbum.SharedAlbumDto;
import skyhold.dto.sharedAlbum.SharedAlbumResponse;
import skyhold.dto.sharedAlbum.SharedAlbumUpdateRequest;
import skyhold.exeption.ConditionsNotMetException;
import skyhold.exeption.NotFoundException;
import skyhold.model.Album;
import skyhold.model.User;

import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
@Service
@RequiredArgsConstructor
public class SharedAlbumService {
    private final SharedAlbumRepository sharedAlbumRepository;
    private final AccessService accessService;
    private final UserService userService;
    private final AlbumRepository albumRepository;
    @Transactional(readOnly = true)
    public List<SharedAlbumDto> getSharedAlbums(String token) {
        User user = userService.findByToken(token);

        return sharedAlbumRepository.getSharedAlbums(user.getId());
    }

    public SharedAlbumResponse createSharedAlbums(String token, SharedAlbumCreateRequest request) {
        User user = userService.findByToken(token);

        if (albumRepository.existsByUserIdAndName(user.getId(), request.getName())) {
            throw new ConditionsNotMetException("Альбом с таким именем уже существует");
        }

        Album album = new Album();
        album.setName(request.getName());
        album.setUserId(user.getId());
        album.setVisibility("shared");
        Album saved = albumRepository.save(album);

        for (Long id : request.getMemberIds()) {
            User member = userService.findById(id);
            sharedAlbumRepository.addMemberToAlbum(album.getId(), member.getId());
        }

        sharedAlbumRepository.addMemberToAlbum(album.getId(), user.getId());

        AlbumResponse albumResponse = new AlbumResponse(saved.getId(), saved.getName(), saved.getVisibility());
        return new SharedAlbumResponse(request.getMemberIds(), albumResponse);
    }

    public void updateSharedAlbum(String token, Long albumId, SharedAlbumUpdateRequest request) {
        User user = userService.findByToken(token);

        Album album = albumRepository.findById(albumId)
                .orElseThrow(() -> new NotFoundException("Альбом не найден"));

        if (!accessService.isOwner(album.getUserId(), user.getId())) {
            throw new NotFoundException("Альбом не найден");
        }

        if (request.getName() == null || request.getName().trim().isEmpty()) {
            throw new ConditionsNotMetException("Название альбома не может быть пустым");
        }

        // Обновляем название
        album.setName(request.getName().trim());
        albumRepository.update(album);

        // Синхронизация участников
        List<Long> newMemberIds = request.getMemberIds() != null ? request.getMemberIds() : Collections.emptyList();
        List<Long> currentMemberIds = sharedAlbumRepository.findMemberIdsByAlbumId(albumId);

        Set<Long> newSet = new HashSet<>(newMemberIds);
        Set<Long> currentSet = new HashSet<>(currentMemberIds);

        // Добавляем недостающих
        for (Long memberId : newSet) {
            if (!currentSet.contains(memberId)) {
                if (!userService.existsById(memberId)) {
                    throw new NotFoundException("Пользователь с id " + memberId + " не найден");
                }
                sharedAlbumRepository.addMemberToAlbum(albumId, memberId);
            }
        }

        // Удаляем лишних
        for (Long memberId : currentSet) {
            if (!newSet.contains(memberId)) {
                sharedAlbumRepository.removeMemberFromAlbum(albumId, memberId);
            }
        }
    }
    @Transactional(readOnly = true)
    public SharedAlbumDto getSharedAlbumById(String token, Long albumId) {
        User user = userService.findByToken(token);

        return sharedAlbumRepository.getSharedAlbumById(user.getId(), albumId)
                .orElseThrow(() -> new NotFoundException("Альбом не найден"));
    }
}
