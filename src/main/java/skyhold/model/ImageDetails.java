package skyhold.model;

import lombok.Data;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class ImageDetails {
    private Long id;
    private Long ownerId;
    private String filePath;
    private String originalName;
    private LocalDateTime createdAt;
    private boolean isFavorite;
    private List<AlbumInfo> albums;
}