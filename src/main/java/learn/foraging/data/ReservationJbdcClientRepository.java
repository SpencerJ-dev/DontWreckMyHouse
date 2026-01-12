package learn.foraging.data;

import learn.foraging.models.Reservation;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.jdbc.support.GeneratedKeyHolder;

import java.util.List;

public class ReservationJbdcClientRepository implements ReservationRepository {
    private final JdbcClient jdbcClient;
    public ReservationJbdcClientRepository(JdbcClient jdbcClient) {
        this.jdbcClient = jdbcClient;
    }

    @Override
    public Reservation findById(int reservationId) {
        final String sql = """
        select 
            r.reservation_id, r.start_date, r.end_date, r.total,
            l.location_id, l.address, l.city, l.postal_code,
            l.standard_rate, l.weekend_rate,
            st.state_id, st.`name`, st.usps_code,
            host.user_id as host_user_id, host.first_name, host.last_name, host.email, host.phone,
            guest.user_id as guest_user_id, guest.first_name, guest.last_name, guest.email, guest.phone
        from reservation r
        inner join location l on r.location_id = l.location_id
        inner join state st on l.state_id = st.state_id
        inner join `user` host on l.user_id = host.user_id
        inner join `user` guest on r.guest_user_id = guest.user_id
        where r.reservation_id = ?;
        """;

        return jdbcClient.sql(sql)
                .param(reservationId)
                .query(new ReservationMapper())
                .optional()
                .orElse(null);
    }

    @Override
    public List<Reservation> findByLocation(String hostEmail) {
        final String sql = """
        select 
            r.reservation_id, r.start_date, r.end_date, r.total,
            l.location_id, l.address, l.city, l.postal_code,
            l.standard_rate, l.weekend_rate,
            st.state_id, st.`name`, st.usps_code,
            host.user_id as host_user_id, host.first_name, host.last_name, host.email, host.phone,
            guest.user_id as guest_user_id, guest.first_name, guest.last_name, guest.email, guest.phone
        from reservation r
        inner join location l on r.location_id = l.location_id
        inner join state st on l.state_id = st.state_id
        inner join `user` host on l.user_id = host.user_id
        inner join `user` guest on r.guest_user_id = guest.user_id
        where host.email = ?
        order by r.start_date asc;
        """;

        return jdbcClient.sql(sql)
                .param(hostEmail)
                .query(new ReservationMapper())
                .list();
    }
    @Override
    public Reservation book(Reservation reservation) {

        final String sql = """
            insert into reservation (location_id, guest_user_id, start_date, end_date, total)
            values (:location_id, :guest_user_id, :start_date, :end_date, :total);
            """;

        GeneratedKeyHolder keyHolder = new GeneratedKeyHolder();

        jdbcClient.sql(sql)
                .param("location_id", reservation.getLocation_id())
                .param("guest_user_id", reservation.getGuest_user_id())
                .param("start_date", reservation.getStart_date())
                .param("end_date", reservation.getEnd_date())
                .param("total", reservation.getTotal())
                .update(keyHolder, "reservation_id");

        int reservationId = keyHolder.getKey().intValue();
        reservation.setId(reservationId);

        return reservation;
    }


    @Override
    public boolean update(Reservation reservation) {

        final String sql = """
        update reservation set
            start_date = :start_date,
            end_date = :end_date,
            total = :total
        where reservation_id = :reservation_id;
        """;

        int rows = jdbcClient.sql(sql)
                .param("start_date", reservation.getStart_date())
                .param("end_date", reservation.getEnd_date())
                .param("total", reservation.getTotal())
                .param("reservation_id", reservation.getId())
                .update();

        return rows > 0;
    }

    @Override
    public Reservation delete(int reservationId) {

        Reservation existing = findById(reservationId);
        if (existing == null) {
            return null;
        }

        final String sql = "delete from reservation where reservation_id = ?;";

        int rows = jdbcClient.sql(sql)
                .param(reservationId)
                .update();

        return rows > 0 ? existing : null;
    }
}
