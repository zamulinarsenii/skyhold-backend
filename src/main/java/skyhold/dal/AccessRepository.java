package skyhold.dal;

import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
@RequiredArgsConstructor
public class AccessRepository {

    private static final String CAN_ACCESS_ALBUM_SQL =
            "SELECT 1 FROM albums a " +
                    "WHERE a.id = ? " +
                    "AND ( " +
                    "    a.users_id = ? " +
                    "    OR a.visibility = 'public' " +
                    "    OR (a.visibility = 'friends' AND EXISTS ( " +
                    "        SELECT 1 FROM friends f " +
                    "        WHERE f.user_id = LEAST(a.users_id, ?) " +
                    "          AND f.friend_id = GREATEST(a.users_id, ?) " +
                    "          AND f.status = 'accepted' " +
                    "    )) " +
                    "    OR (EXISTS ( " +
                    "        SELECT 1 FROM albums_allowed_users au " +
                    "        WHERE au.album_id = a.id " +
                    "          AND au.user_id = ? " +
                    "    )) " +
                    ") LIMIT 1";

    private static final String CAN_ACCESS_IMAGE_SQL = """
            SELECT 1
            FROM (
                -- владелец изображения
                SELECT 1
                FROM images_storage i
                WHERE i.id = ? AND i.users_id = ?
                UNION
                -- доступ через альбом
                SELECT 1
                FROM album_images ai
                JOIN albums a ON a.id = ai.album_id
                WHERE ai.image_id = ?
                  AND (
                      a.users_id = ?
                      OR a.visibility = 'public'
                      OR (a.visibility = 'friends' AND EXISTS (
                          SELECT 1 FROM friends f
                          WHERE f.user_id = LEAST(a.users_id, ?)
                            AND f.friend_id = GREATEST(a.users_id, ?)
                            AND f.status = 'accepted'
                      ))
                      OR (EXISTS (
                          SELECT 1 FROM albums_allowed_users au
                          WHERE au.album_id = a.id
                            AND au.user_id = ?
                      ))
                  )
            ) AS access_check
            LIMIT 1
            """;
    private final JdbcTemplate jdbcTemplate;

    public boolean existsAccessibleAlbum(Long albumId, Long viewerId) {
        Integer result = jdbcTemplate.query(
                CAN_ACCESS_ALBUM_SQL,
                rs -> rs.next() ? 1 : 0,
                albumId,
                viewerId,
                viewerId,
                viewerId,
                viewerId
        );
        return result != null && result == 1;
    }

    public boolean existsAccessibleImage(Long imageId, Long viewerId) {
        Integer result = jdbcTemplate.query(
                CAN_ACCESS_IMAGE_SQL,
                rs -> rs.next() ? 1 : 0,
                imageId, viewerId,
                imageId,
                viewerId,
                viewerId, viewerId,
                viewerId
        );
        return result != null && result == 1;
    }
}