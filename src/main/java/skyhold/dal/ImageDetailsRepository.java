package skyhold.dal;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;
import skyhold.model.ImageDetails;

import java.util.Optional;

@Repository
public class ImageDetailsRepository extends BaseRepository<ImageDetails> {
    private static final String FIND_IMAGE_DETAILS_SQL =
            "SELECT i.id, i.users_id AS owner_id, i.file_path, i.original_name, i.created_at, " +
                    "       CASE WHEN ufi.users_id IS NOT NULL THEN TRUE ELSE FALSE END AS is_favorite, " +
                    "       COALESCE( " +
                    "           (SELECT json_agg(json_build_object('id', a.id, 'name', a.name, 'visibility', a.visibility)) " +
                    "            FROM album_images ahis " +
                    "            JOIN albums a ON a.id = ahis.album_id " +
                    "            WHERE ahis.image_id = i.id), " +
                    "           '[]'::json) AS albums " +
                    "FROM images_storage i " +
                    "LEFT JOIN user_favorite_images ufi ON ufi.image_id = i.id AND ufi.users_id = ? " +
                    "WHERE i.id = ?";

    public ImageDetailsRepository(JdbcTemplate jdbcTemplate, RowMapper<ImageDetails> mapper) {
        super(jdbcTemplate, mapper);
    }

    public Optional<ImageDetails> findImageDetailsById(Long imageId, Long currentUserId) {
        return findOne(FIND_IMAGE_DETAILS_SQL, currentUserId, imageId);
    }

}