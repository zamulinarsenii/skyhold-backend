package skyhold.dto.images;

import lombok.Data;
import skyhold.model.AlbumInfo;

import java.time.LocalDateTime;
import java.util.List;

@Data
public class ImageDetailsDto {
        private Long id;
        private Long ownerId;
        private String originalName;
        private LocalDateTime createdAt;
        private boolean isFavorite;
        private List<AlbumInfo> albums;
}
