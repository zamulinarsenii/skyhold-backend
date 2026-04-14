package skyhold.dal.mappers;

import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Component;
import skyhold.model.AlbumInfo;
import skyhold.model.ImageDetails;

import java.sql.ResultSet;
import java.sql.SQLException;

@Component
public class ImageDetailsRowMapper implements RowMapper<ImageDetails> {
    @Override
    public ImageDetails mapRow(ResultSet rs, int rowNum) throws SQLException {
        ImageDetails details = new ImageDetails();
        details.setId(rs.getLong("id"));
        details.setOwnerId(rs.getLong("owner_id"));
        details.setFilePath(rs.getString("file_path"));
        details.setOriginalName(rs.getString("original_name"));
        details.setCreatedAt(rs.getTimestamp("created_at").toLocalDateTime());
        details.setFavorite(rs.getBoolean("is_favorite"));
        String albumsJson = rs.getString("albums");
        details.setAlbums(AlbumInfo.fromJsonArray(albumsJson));
        return details;
    }
}
