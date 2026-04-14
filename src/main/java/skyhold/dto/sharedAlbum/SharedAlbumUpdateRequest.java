package skyhold.dto.sharedAlbum;

import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
@Data
@NoArgsConstructor
public class SharedAlbumUpdateRequest {
    private List<Long> memberIds;
    private String name;
}
