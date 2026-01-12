package learn.foraging.data;

import learn.foraging.models.Reservation;

import java.util.List;

public interface ReservationRepository {

    Reservation findById(int reservationId);

    List<Reservation> findByLocation(String hostEmail);
    //View Reservation for a location by host email

    Reservation book(Reservation reservation);
    //Book a reservation by getting guest
//    Guest, host, and start and end dates are required.
//    The guest and host must already exist in the database.
//    The start date must come before the end date.
//    The reservation may never overlap existing reservation dates.
//    The start date must be in the future.

    boolean update(Reservation reservation);

//    Find a reservation.
//    Start and end date can be edited. No other data can be edited.
//    Recalculate the total, display a summary, and ask the administrator to confirm.

    Reservation delete(int reservationID);
    //
//
//    Find a reservation.
//    Only future reservations are shown.
//    On success, display a message.

}
