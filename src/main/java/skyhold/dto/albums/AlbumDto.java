package skyhold.dto.albums;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class AlbumDto {
    private Long id;
    private Long lastImageId;
    private String name;
    private Long ownerId;
    private String visibility;
    private int imageCount;
}
