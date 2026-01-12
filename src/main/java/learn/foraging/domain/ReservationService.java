package learn.foraging.domain;

import learn.foraging.data.ReservationRepository;
import learn.foraging.data.LocationRepository;
import learn.foraging.data.UserRepository;
import learn.foraging.models.Reservation;
import learn.foraging.models.User;
import learn.foraging.models.Location;

import java.time.LocalDate;
import java.util.List;

public class ReservationService {

    private final ReservationRepository reservationRepository;
    private final UserRepository userRepository;
    private final LocationRepository locationRepository;

    public ReservationService(ReservationRepository reservationRepository,
                              UserRepository userRepository,
                              LocationRepository locationRepository) {
        this.reservationRepository = reservationRepository;
        this.userRepository = userRepository;
        this.locationRepository = locationRepository;
    }

    public Result<List<Reservation>> findByHostEmail(String hostEmail) {

        Result<List<Reservation>> result = new Result<>();

        if (hostEmail == null || hostEmail.isBlank()) {
            result.addErrorMessage("Host email is required.");
            return result;
        }

        User host = userRepository.findByEmail(hostEmail);
        if (host == null) {
            result.addErrorMessage("Host not found.");
            return result;
        }

        List<Reservation> reservations = reservationRepository.findByLocation(hostEmail);

        if (reservations == null || reservations.isEmpty()) {
            result.addErrorMessage("Host has no reservations.");
            return result;
        }

        result.setPayload(reservations);
        return result;
    }

    public Result<Reservation> book(String guestEmail, String hostEmail, LocalDate start, LocalDate end) {

        Result<Reservation> result = new Result<>();

        if (guestEmail == null || guestEmail.isBlank()) {
            result.addErrorMessage("Guest email is required.");
        }
        if (hostEmail == null || hostEmail.isBlank()) {
            result.addErrorMessage("Host email is required.");
        }
        if (start == null) {
            result.addErrorMessage("Start date is required.");
        }
        if (end == null) {
            result.addErrorMessage("End date is required.");
        }
        if (!result.isSuccess()) {
            return result;
        }

        // guest + host must exist
        User guest = userRepository.findByEmail(guestEmail);
        if (guest == null) {
            result.addErrorMessage("Guest not found.");
            return result;
        }

        User host = userRepository.findByEmail(hostEmail);
        if (host == null) {
            result.addErrorMessage("Host not found.");
            return result;
        }

        if (!start.isBefore(end)) {
            result.addErrorMessage("Start date must be before end date.");
            return result;
        }

        if (!start.isAfter(LocalDate.now())) {
            result.addErrorMessage("Start date must be in the future.");
            return result;
        }

        // ✅ host location + rates
        Location location = locationRepository.findByHostEmail(hostEmail);
        if (location == null) {
            result.addErrorMessage("Host location not found.");
            return result;
        }

        // ✅ overlap check against existing reservations
        List<Reservation> existing = reservationRepository.findByLocation(hostEmail);
        if (existing == null) {
            existing = List.of();
        }

        for (Reservation r : existing) {
            LocalDate existingStart = LocalDate.parse(r.getStart_date());
            LocalDate existingEnd = LocalDate.parse(r.getEnd_date());

            // overlap if start < existingEnd AND end > existingStart
            if (start.isBefore(existingEnd) && end.isAfter(existingStart)) {
                result.addErrorMessage("Reservation dates overlap an existing reservation.");
                return result;
            }
        }

        // ✅ build reservation to insert
        Reservation reservation = new Reservation();
        reservation.setLocation_id(location.getLocation_id());
        reservation.setGuest_user_id(guest.getUser_id());
        reservation.setStart_date(start.toString()); // yyyy-MM-dd
        reservation.setEnd_date(end.toString());     // yyyy-MM-dd

        // ✅ calculate total from location rates
        reservation.calculateTotal(location.getStandard_rate(), location.getWeekend_rate());

        // ✅ insert
        reservation = reservationRepository.book(reservation);

        result.setPayload(reservation);
        return result;
    }
    public Result<Reservation> update(int reservationId,
                                      String guestEmail,
                                      String hostEmail,
                                      LocalDate start,
                                      LocalDate end) {

        Result<Reservation> result = new Result<>();

        // required fields
        if (reservationId <= 0) {
            result.addErrorMessage("Reservation id is required.");
        }
        if (guestEmail == null || guestEmail.isBlank()) {
            result.addErrorMessage("Guest email is required.");
        }
        if (hostEmail == null || hostEmail.isBlank()) {
            result.addErrorMessage("Host email is required.");
        }
        if (start == null) {
            result.addErrorMessage("Start date is required.");
        }
        if (end == null) {
            result.addErrorMessage("End date is required.");
        }
        if (!result.isSuccess()) {
            return result;
        }

        // guest + host must exist
        User guest = userRepository.findByEmail(guestEmail);
        if (guest == null) {
            result.addErrorMessage("Guest not found.");
            return result;
        }

        User host = userRepository.findByEmail(hostEmail);
        if (host == null) {
            result.addErrorMessage("Host not found.");
            return result;
        }

        // reservation must exist
        Reservation existingReservation = reservationRepository.findById(reservationId);
        if (existingReservation == null) {
            result.addErrorMessage("Reservation not found.");
            return result;
        }

        // make sure this reservation actually belongs to given host + guest
        // (host is inferred via location, so verify by host's reservation list)
        boolean belongsToHost = false;
        for (Reservation r : reservationRepository.findByLocation(hostEmail)) {
            if (r.getId() == reservationId) {
                belongsToHost = true;
                break;
            }
        }
        if (!belongsToHost) {
            result.addErrorMessage("Reservation does not belong to that host.");
            return result;
        }

        if (existingReservation.getGuest_user_id() != guest.getUser_id()) {
            result.addErrorMessage("Reservation does not belong to that guest.");
            return result;
        }

        // date rules
        if (!start.isBefore(end)) {
            result.addErrorMessage("Start date must be before end date.");
            return result;
        }

        // overlap check (exclude itself)
        List<Reservation> hostReservations = reservationRepository.findByLocation(hostEmail);

        for (Reservation r : hostReservations) {
            if (r.getId() == reservationId) {
                continue; // don't compare against itself
            }

            LocalDate rStart = LocalDate.parse(r.getStart_date());
            LocalDate rEnd = LocalDate.parse(r.getEnd_date());

            if (start.isBefore(rEnd) && end.isAfter(rStart)) {
                result.addErrorMessage("Reservation dates overlap an existing reservation.");
                return result;
            }
        }

        // location + rates for total
        Location location = locationRepository.findByHostEmail(hostEmail);
        if (location == null) {
            result.addErrorMessage("Host location not found.");
            return result;
        }

        // build updated reservation (same id/location/guest)
        Reservation updated = new Reservation();
        updated.setId(existingReservation.getId());
        updated.setLocation_id(existingReservation.getLocation_id());
        updated.setGuest_user_id(existingReservation.getGuest_user_id());
        updated.setStart_date(start.toString());
        updated.setEnd_date(end.toString());

        updated.calculateTotal(location.getStandard_rate(), location.getWeekend_rate());

        boolean success = reservationRepository.update(updated);
        if (!success) {
            result.addErrorMessage("Update failed.");
            return result;
        }

        result.setPayload(updated);
        return result;
    }
    public Reservation findById(int reservationId) {
        return reservationRepository.findById(reservationId);
    }

    public Result<Reservation> deleteByHost(String hostEmail, int reservationId) {

        Result<Reservation> result = new Result<>();

        if (hostEmail == null || hostEmail.isBlank()) {
            result.addErrorMessage("Host email is required.");
            return result;
        }

        if (reservationId <= 0) {
            result.addErrorMessage("Reservation id is required.");
            return result;
        }

        // host must exist
        User host = userRepository.findByEmail(hostEmail);
        if (host == null) {
            result.addErrorMessage("Host not found.");
            return result;
        }

        // reservation must exist
        Reservation existing = reservationRepository.findById(reservationId);
        if (existing == null) {
            result.addErrorMessage("Reservation not found.");
            return result;
        }

        // reservation must belong to that host (compare against host's list)
        List<Reservation> hostReservations = reservationRepository.findByLocation(hostEmail);
        boolean belongsToHost = false;

        for (Reservation r : hostReservations) {
            if (r.getId() == reservationId) {
                belongsToHost = true;
                break;
            }
        }

        if (!belongsToHost) {
            result.addErrorMessage("Reservation does not belong to that host.");
            return result;
        }

        // must be future
        LocalDate start = LocalDate.parse(existing.getStart_date());
        if (!start.isAfter(LocalDate.now())) {
            result.addErrorMessage("Only future reservations may be canceled.");
            return result;
        }

        Reservation deleted = reservationRepository.delete(reservationId);
        if (deleted == null) {
            result.addErrorMessage("Reservation could not be canceled.");
            return result;
        }

        result.setPayload(deleted);
        return result;
    }
    public User findUserById(int userId) {
        return userRepository.findById(userId);
    }
}
