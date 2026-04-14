package skyhold.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import skyhold.dal.AccessRepository;

@Service
@RequiredArgsConstructor
public class AccessService {

    private final AccessRepository accessRepository;

    public boolean canAccessAlbum(Long albumId, Long viewerId) {
        return accessRepository.existsAccessibleAlbum(albumId, viewerId);
    }
    public boolean canAccessImage(Long imageId, Long viewerId) {
        return accessRepository.existsAccessibleImage(imageId, viewerId);
    }
    public boolean isOwner(Long albumOwnerId, Long userId) {
        return albumOwnerId != null && albumOwnerId.equals(userId);
    }

}