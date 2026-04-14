package skyhold.dto.albums;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class AlbumResponse {
    private Long id;
    private String name;
    private String visibility;
}
