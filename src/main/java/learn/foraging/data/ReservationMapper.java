package learn.foraging.data;

import learn.foraging.models.Location;
import learn.foraging.models.Reservation;
import learn.foraging.models.State;
import learn.foraging.models.User;
import org.springframework.jdbc.core.RowMapper;

import java.sql.ResultSet;
import java.sql.SQLException;

public class ReservationMapper implements RowMapper<Reservation> {

    @Override
    public Reservation mapRow(ResultSet rs, int rowNum) throws SQLException {

        Reservation reservation = new Reservation();

        reservation.setId(rs.getInt("reservation_id"));
        reservation.setLocation_id(rs.getInt("location_id"));
        reservation.setGuest_user_id(rs.getInt("guest_user_id"));
        reservation.setStart_date(rs.getString("start_date"));
        reservation.setEnd_date(rs.getString("end_date"));

        int standardRate = rs.getInt("standard_rate");
        int weekendRate = rs.getInt("weekend_rate");

        // calculates and sets reservation.total
        reservation.calculateTotal(standardRate, weekendRate);

        return reservation;
    }
}