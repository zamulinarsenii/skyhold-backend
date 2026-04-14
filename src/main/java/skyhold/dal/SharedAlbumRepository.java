package skyhold.dal;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;
import skyhold.dto.sharedAlbum.SharedAlbumDto;
import skyhold.model.Album;

import java.util.List;
import java.util.Optional;

@Repository
public class SharedAlbumRepository extends BaseRepository<SharedAlbumDto> {
    private static final String UPDATE_SQL =
            "UPDATE albums SET name = ?, visibility = CAST(? AS visibility_enum) WHERE id = ? AND users_id = ?";

    private static final String SHARED_ALBUM_SQL =
            "SELECT " +
                    "    a.id, " +
                    "    a.name, " +
                    "    a.users_id, " +
                    "    a.visibility::text AS visibility, " +
                    "    li.last_image_id, " +
                    "    ic.image_count, " +
                    "    COALESCE(array_agg(DISTINCT au.user_id), '{}') AS member_ids " +
                    "FROM albums a " +
                    "LEFT JOIN albums_allowed_users au ON au.album_id = a.id " +
                    "LEFT JOIN LATERAL ( " +
                    "    SELECT i.id AS last_image_id " +
                    "    FROM album_images ahis " +
                    "    JOIN images_storage i ON i.id = ahis.image_id " +
                    "    WHERE ahis.album_id = a.id " +
                    "    ORDER BY i.created_at DESC " +
                    "    LIMIT 1 " +
                    ") li ON true " +
                    "LEFT JOIN LATERAL ( " +
                    "    SELECT COUNT(*) AS image_count " +
                    "    FROM album_images ahis " +
                    "    WHERE ahis.album_id = a.id " +
                    ") ic ON true " +
                    "WHERE ( " +
                    "    a.users_id = ? " +
                    "    OR EXISTS ( " +
                    "        SELECT 1 " +
                    "        FROM albums_allowed_users au2 " +
                    "        WHERE au2.album_id = a.id " +
                    "          AND au2.user_id = ? " +
                    "    ) " +
                    ") ";
    private static final String FIND_SHARED_ALBUMS_SQL =
            SHARED_ALBUM_SQL +
                    "AND a.visibility = 'shared' " +
                    "GROUP BY a.id, li.last_image_id, ic.image_count " +
                    "ORDER BY a.id";
    private static final String FIND_SHARED_ALBUM_BY_ID_SQL =
            SHARED_ALBUM_SQL +
                    "AND a.visibility = 'shared' " +
                    "AND a.id = ? " +
                    "GROUP BY a.id, li.last_image_id, ic.image_count " +
                    "ORDER BY a.id";
    private static final String INSERT_MEMBER_TO_ALBUM_SQL =
            "INSERT INTO albums_allowed_users (album_id, user_id) VALUES (?, ?) ON CONFLICT DO NOTHING";
    private static final String FIND_MEMBER_IDS_BY_ALBUM_ID_SQL =
            "SELECT user_id FROM albums_allowed_users WHERE album_id = ?";
    private static final String REMOVE_MEMBER_FROM_ALBUM_SQL =
            "DELETE FROM albums_allowed_users WHERE album_id = ? AND user_id = ?";

    public SharedAlbumRepository(JdbcTemplate jdbcTemplate,
                                 RowMapper<SharedAlbumDto> mapper) {
        super(jdbcTemplate, mapper);
    }

    public List<Long> findMemberIdsByAlbumId(Long albumId) {
        return jdbcTemplate.queryForList(FIND_MEMBER_IDS_BY_ALBUM_ID_SQL, Long.class, albumId);
    }

    public void removeMemberFromAlbum(Long albumId, Long userId) {
        jdbcTemplate.update(REMOVE_MEMBER_FROM_ALBUM_SQL, albumId, userId);
    }

    public void update(Album album) {
        update(UPDATE_SQL, album.getName(), album.getVisibility(), album.getId(), album.getUserId());
    }

    public void addMemberToAlbum(Long albumId, Long userId) {
        update(INSERT_MEMBER_TO_ALBUM_SQL, albumId, userId);
    }

    public List<SharedAlbumDto> getSharedAlbums(Long userId) {
        return findMany(
                FIND_SHARED_ALBUMS_SQL,
                userId,
                userId
        );
    }

    public Optional<SharedAlbumDto> getSharedAlbumById(Long userId, Long albumId) {
        return findOne(
                FIND_SHARED_ALBUM_BY_ID_SQL,
                userId,
                userId,
                albumId
        );

    }
}
