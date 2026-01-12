package learn.foraging.data;

import learn.foraging.models.Location;
import org.springframework.jdbc.core.RowMapper;

import java.sql.ResultSet;
import java.sql.SQLException;

public class LocationMapper implements RowMapper<Location> {

    @Override
    public Location mapRow(ResultSet rs, int rowNum) throws SQLException {
        return new Location(
                rs.getInt("location_id"),
                rs.getInt("user_id"),
                rs.getString("address"),
                rs.getString("city"),
                rs.getString("postal_code"),
                rs.getInt("state_id"),
                rs.getInt("standard_rate"),
                rs.getInt("weekend_rate")
        );
    }
}
