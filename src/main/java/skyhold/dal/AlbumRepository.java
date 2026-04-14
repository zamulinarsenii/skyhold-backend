package skyhold.dal;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;
import skyhold.dal.mappers.AlbumDtoRowMapper;
import skyhold.dal.mappers.ImageRowMapper;
import skyhold.dto.albums.AlbumDto;
import skyhold.model.Album;
import skyhold.model.Image;

import java.util.List;
import java.util.Optional;

@Repository
public class AlbumRepository extends BaseRepository<Album> {

    private static final String INSERT_SQL =
            "INSERT INTO albums (name, users_id, visibility) VALUES (?, ?, CAST(? AS visibility_enum)) RETURNING id";

    private static final String UPDATE_SQL =
            "UPDATE albums SET name = ?, visibility = CAST(? AS visibility_enum) WHERE id = ? AND users_id = ?";

    private static final String DELETE_BY_ID_SQL =
            "DELETE FROM albums WHERE id = ? AND users_id = ?";

    private static final String FIND_BY_ID_SIMPLE_SQL =
            "SELECT id, name, users_id, visibility::text AS visibility FROM albums WHERE id = ?";

    private static final String COUNT_BY_USER_AND_NAME_SQL =
            "SELECT COUNT(*) FROM albums WHERE users_id = ? AND name = ?";
    private static final String LATERAL_IMAGE_INFO =
            "LEFT JOIN LATERAL ( " +
                    "    SELECT i.id AS last_image_id " +
                    "    FROM album_images ahis " +
                    "    JOIN images_storage i ON i.id = ahis.image_id " +
                    "    WHERE ahis.album_id = a.id " +
                    "      AND NOT EXISTS ( " +
                    "          SELECT 1 FROM user_basket_images ubi " +
                    "          WHERE ubi.image_id = i.id " +
                    "            AND ubi.users_id = ? " +
                    "      ) " +
                    "    ORDER BY i.created_at DESC " +
                    "    LIMIT 1 " +
                    ") li ON true " +

                    "LEFT JOIN LATERAL ( " +
                    "    SELECT COUNT(*) AS image_count " +
                    "    FROM album_images ahis " +
                    "    JOIN images_storage i ON i.id = ahis.image_id " +
                    "    WHERE ahis.album_id = a.id " +
                    "      AND NOT EXISTS ( " +
                    "          SELECT 1 FROM user_basket_images ubi " +
                    "          WHERE ubi.image_id = i.id " +
                    "            AND ubi.users_id = ? " +
                    "      ) " +
                    ") ic ON true ";

    private static final String FIND_BY_USER_ID_WITH_LAST_IMAGE_SQL =
            "SELECT " +
                    "    a.id, " +
                    "    a.name, " +
                    "    a.users_id, " +
                    "    a.visibility::text AS visibility, " +
                    "    li.last_image_id, " +
                    "    ic.image_count " +
                    "FROM albums a " +
                    LATERAL_IMAGE_INFO +
                    "WHERE (a.users_id = ?  AND a.visibility <> 'shared') " +
                    "ORDER BY a.id";

    private static final String FIND_BY_ID_WITH_LAST_IMAGE_SQL =
            "SELECT " +
                    "    a.id, " +
                    "    a.name, " +
                    "    a.users_id, " +
                    "    a.visibility::text AS visibility, " +
                    "    li.last_image_id, " +
                    "    ic.image_count " +
                    "FROM albums a " +
                    LATERAL_IMAGE_INFO +
                    "WHERE a.id = ?";
    private static final String INSERT_IMAGE_TO_ALBUM_SQL =
            "INSERT INTO album_images (album_id, image_id) VALUES (?, ?) ON CONFLICT DO NOTHING";
    private static final String DELETE_IMAGE_FROM_ALBUM_SQL =
            "DELETE FROM album_images WHERE album_id = ? AND image_id = ?";
    private static final String EXISTS_IMAGE_IN_ALBUM_SQL =
            "SELECT COUNT(*) FROM album_images WHERE album_id = ? AND image_id = ?";

    private static final String FIND_PROFILE_ALBUMS_BY_USER_ID_SQL =
            "SELECT " +
                    "    a.id, " +
                    "    a.name, " +
                    "    a.users_id, " +
                    "    a.visibility::text AS visibility, " +
                    "    li.last_image_id, " +
                    "    ic.image_count " +
                    "FROM albums a " +
                    LATERAL_IMAGE_INFO +
                    "WHERE a.users_id = ? " +
                    "AND ( " +
                    "    a.visibility = 'public' " +
                    "    OR (a.visibility = 'friends' AND EXISTS ( " +
                    "        SELECT 1 FROM friends f " +
                    "        WHERE f.user_id = LEAST(a.users_id, ?) " +
                    "          AND f.friend_id = GREATEST(a.users_id, ?) " +
                    "          AND f.status = 'accepted' " +
                    "    )) " +
                    ") " +
                    "ORDER BY a.id";


    private final AlbumDtoRowMapper albumDtoRowMapper;

    public AlbumRepository(JdbcTemplate jdbcTemplate,
                           RowMapper<Album> mapper,
                           AlbumDtoRowMapper albumDtoRowMapper) {
        super(jdbcTemplate, mapper);
        this.albumDtoRowMapper = albumDtoRowMapper;
    }

    public Album save(Album album) {
        Long id = insert(INSERT_SQL, album.getName(), album.getUserId(), album.getVisibility());
        album.setId(id);
        return album;
    }

    public void update(Album album) {
        update(UPDATE_SQL, album.getName(), album.getVisibility(), album.getId(), album.getUserId());
    }

    public void deleteById(Long id, Long userId) {
        update(DELETE_BY_ID_SQL, id, userId);
    }

    public Optional<Album> findById(Long id) {
        return findOne(FIND_BY_ID_SIMPLE_SQL, id);
    }

    public boolean existsByUserIdAndName(Long userId, String name) {
        return exists(COUNT_BY_USER_AND_NAME_SQL, userId, name);
    }

    public List<AlbumDto> findAlbumsWithLastImageByUserId(Long userId) {
        return findMany(FIND_BY_USER_ID_WITH_LAST_IMAGE_SQL, albumDtoRowMapper, userId, userId, userId);
    }

    public Optional<AlbumDto> findAlbumWithLastImageById(Long albumId, Long viewerId) {
        return findOne(FIND_BY_ID_WITH_LAST_IMAGE_SQL, albumDtoRowMapper, viewerId, viewerId, albumId);
    }

    public void addImageToAlbum(Long albumId, Long imageId) {
        update(INSERT_IMAGE_TO_ALBUM_SQL, albumId, imageId);
    }

    public void removeImagesFromAlbum(Long albumId, Long imageId) {
        delete(DELETE_IMAGE_FROM_ALBUM_SQL, albumId, imageId);
    }

    public boolean existsImageInAlbum(Long albumId, Long imageId) {
        return exists(EXISTS_IMAGE_IN_ALBUM_SQL, albumId, imageId);
    }

    public List<AlbumDto> findProfileAlbumsByUserId(Long ownerId, Long viewerId) {
        return findMany(
                FIND_PROFILE_ALBUMS_BY_USER_ID_SQL,
                albumDtoRowMapper,
                viewerId,
                viewerId,
                ownerId,
                viewerId,
                viewerId
        );
    }

}