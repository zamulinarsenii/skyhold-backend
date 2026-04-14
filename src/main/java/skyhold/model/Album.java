package skyhold.model;

import lombok.Data;

@Data
public class Album {
    private Long id;
    private String name;
    private Long userId;
    private String visibility;
}
