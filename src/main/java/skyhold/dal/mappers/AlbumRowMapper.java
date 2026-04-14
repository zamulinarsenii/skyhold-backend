package skyhold.dal.mappers;

import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Component;
import skyhold.model.Album;


import java.sql.ResultSet;
import java.sql.SQLException;
@Component
public class AlbumRowMapper implements RowMapper<Album> {
    @Override
    public Album mapRow(ResultSet rs, int rowNum) throws SQLException {
        Album album = new Album();
        album.setId(rs.getLong("id"));
        album.setUserId(rs.getLong("users_id"));
        album.setName(rs.getString("name"));
        album.setVisibility(rs.getString("visibility"));
        return album;
    }
}
