package skyhold.model;

import lombok.Data;

import java.util.List;
@Data
public class SharedAlbum {
    private List<Long> memberIds;
    private Album album;
}
