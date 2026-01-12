package learn.foraging.data;

import learn.foraging.models.Location;
import org.springframework.jdbc.core.simple.JdbcClient;

public class LocationJbdcRepository implements LocationRepository{

    private final JdbcClient jdbcClient;

    public LocationJbdcRepository(JdbcClient jdbcClient) {
        this.jdbcClient = jdbcClient;
    }

    @Override
    public Location findById(int locationId) {
        final String sql = """
            select location_id, user_id, address, city, postal_code, state_id, standard_rate, weekend_rate
            from location
            where location_id = ?;
            """;

        return jdbcClient.sql(sql)
                .param(locationId)
                .query(new LocationMapper())
                .optional()
                .orElse(null);
    }

    @Override
    public Location findByUserId(int userId) {
        final String sql = """
            select location_id, user_id, address, city, postal_code, state_id, standard_rate, weekend_rate
            from location
            where user_id = ?;
            """;

        return jdbcClient.sql(sql)
                .param(userId)
                .query(new LocationMapper())
                .optional()
                .orElse(null);
    }

    @Override
    public Location findByHostEmail(String hostEmail) {
        final String sql = """
            select l.location_id, l.user_id, l.address, l.city, l.postal_code, l.state_id, l.standard_rate, l.weekend_rate
            from location l
            inner join `user` u on l.user_id = u.user_id
            where u.email = ?;
            """;

        return jdbcClient.sql(sql)
                .param(hostEmail)
                .query(new LocationMapper())
                .optional()
                .orElse(null);
    }
}
