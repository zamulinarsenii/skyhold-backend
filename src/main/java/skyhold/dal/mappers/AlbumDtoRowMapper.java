package skyhold.dal.mappers;

import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Component;
import skyhold.dto.albums.AlbumDto;

import java.sql.ResultSet;
import java.sql.SQLException;
@Component
public class AlbumDtoRowMapper implements RowMapper<AlbumDto> {
    @Override
    public AlbumDto mapRow(ResultSet rs, int rowNum) throws SQLException {
        Long lastImageId = rs.getLong("last_image_id");
        if (rs.wasNull()) lastImageId = null;
        return new AlbumDto(
                rs.getLong("id"),
                lastImageId,
                rs.getString("name"),
                rs.getLong("users_id"),
                rs.getString("visibility"),
                rs.getInt("image_count")
        );
    }
}
