package skyhold.dto.albums;

import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class AlbumUpdateRequest {
    private String name;
    private String visibility;
}
