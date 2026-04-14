package skyhold.model;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.Data;
import java.util.Collections;
import java.util.List;

@Data
public class AlbumInfo {
    private Long id;
    private String name;
    private String visibility;  // 'private', 'public', 'friends', 'selected_friends'

    private static final ObjectMapper mapper = new ObjectMapper();

    public static List<AlbumInfo> fromJsonArray(String json) {
        if (json == null || json.isBlank() || "[]".equals(json)) {
            return Collections.emptyList();
        }
        try {
            return mapper.readValue(json, new TypeReference<List<AlbumInfo>>() {});
        } catch (Exception e) {
            throw new RuntimeException("Ошибка парсинга JSON альбомов", e);
        }
    }
}