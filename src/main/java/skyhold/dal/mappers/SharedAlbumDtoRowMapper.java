package skyhold.dal.mappers;

import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Component;
import skyhold.dto.albums.AlbumDto;
import skyhold.dto.sharedAlbum.SharedAlbumDto;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

@Component
public class SharedAlbumDtoRowMapper implements RowMapper<SharedAlbumDto> {

    private final AlbumDtoRowMapper albumDtoRowMapper;

    public SharedAlbumDtoRowMapper(AlbumDtoRowMapper albumDtoRowMapper) {
        this.albumDtoRowMapper = albumDtoRowMapper;
    }

    @Override
    public SharedAlbumDto mapRow(ResultSet rs, int rowNum) throws SQLException {
        SharedAlbumDto sharedAlbumDto = new SharedAlbumDto();
        AlbumDto albumDto = albumDtoRowMapper.mapRow(rs, rowNum);
        sharedAlbumDto.setAlbum(albumDto);
        sharedAlbumDto.setMemberIds(readMemberIds(rs, "member_ids"));
        return sharedAlbumDto;
    }

    private List<Long> readMemberIds(ResultSet rs, String column) throws SQLException {
        java.sql.Array sqlArray = rs.getArray(column);
        if (sqlArray == null) {
            return List.of();
        }

        Object[] objects = (Object[]) sqlArray.getArray();

        return java.util.Arrays.stream(objects)
                .map(o -> ((Number) o).longValue())
                .toList();
    }
}