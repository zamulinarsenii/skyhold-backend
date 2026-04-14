package skyhold.dto.sharedAlbum;

import lombok.AllArgsConstructor;
import lombok.Data;
import skyhold.dto.albums.AlbumResponse;

import java.util.List;

@Data
@AllArgsConstructor
public class SharedAlbumResponse {
    private List<Long> memberIds;
    private AlbumResponse albumResponse;
}
