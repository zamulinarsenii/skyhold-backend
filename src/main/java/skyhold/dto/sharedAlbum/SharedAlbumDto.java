package skyhold.dto.sharedAlbum;

import lombok.Data;
import skyhold.dto.albums.AlbumDto;

import java.util.List;
@Data
public class SharedAlbumDto {
    private List<Long> memberIds;
    private AlbumDto album;
}
