package skyhold.dto.albums;

import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class AlbumCreateRequest {
    private String name;
    private String visibility;
}
