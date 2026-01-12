package learn.foraging.ui;

import learn.foraging.data.LocationRepository;
import learn.foraging.data.UserRepository;
import learn.foraging.domain.ReservationService;
import learn.foraging.domain.Result;
import learn.foraging.models.Location;
import learn.foraging.models.Reservation;
import learn.foraging.models.User;

import java.time.LocalDate;
import java.util.List;

public class Controller {

    private final ReservationService reservationService;
    private final LocationRepository locationRepository;
    private final UserRepository userRepository;
    private final View view;

    public Controller(ReservationService reservationService,
                      LocationRepository locationRepository,
                      UserRepository userRepository,
                      View view) {
        this.reservationService = reservationService;
        this.locationRepository = locationRepository;
        this.userRepository = userRepository;
        this.view = view;
    }

    public void run() {
        view.displayHeader("Welcome to Don't Wreck My House");
        try {
            runAppLoop();
        } catch (Exception ex) {
            view.displayException(ex);
        }
        view.displayHeader("Goodbye.");
    }

    private void runAppLoop() {
        MainMenuOption option;
        do {
            option = view.selectMainMenuOption();

            switch (option) {
                case VIEW_RESERVATIONS_FOR_HOST_LOCATION:
                    viewReservationsForHostLocation();
                    break;

                case MAKE_RESERVATION:
                    makeReservation();
                    break;

                case UPDATE_RESERVATION:
                    updateReservation();;
                    break;
                case DELETE_RESERVATION:
                    deleteReservation();
                    break;
                case EXIT:
                    view.displayHeader("Goodbye.");
                    break;
            }

            if (option != MainMenuOption.EXIT) {
                view.enterToContinue();
            }

        } while (option != MainMenuOption.EXIT);
    }

    private void viewReservationsForHostLocation() {
        view.displayHeader(MainMenuOption.VIEW_RESERVATIONS_FOR_HOST_LOCATION.getMessage());

        String hostEmail = view.readHostEmail();

        Result<List<Reservation>> result = reservationService.findByHostEmail(hostEmail);
        if (!result.isSuccess()) {
            view.displayStatus(false, result.getErrorMessages());
            return;
        }

        User host = userRepository.findByEmail(hostEmail);
        if (host == null) {
            view.displayStatus(false, "Host not found.");
            return;
        }

        Location location = locationRepository.findByHostEmail(hostEmail);
        if (location == null) {
            view.displayStatus(false, "Host does not have a location.");
            return;
        }

        view.displayHostLocation(host, location);

        for (Reservation r : result.getPayload()) {
            User guest = userRepository.findById(r.getGuest_user_id());
            view.displayReservationLine(r, guest);
        }
    }
    public void makeReservation() {
        view.displayHeader("Make a Reservation");

        String guestEmail = view.readGuestEmail();
        String hostEmail = view.readHostEmail();

        view.displayMakeReservationHeader(guestEmail, hostEmail);

        User host = userRepository.findByEmail(hostEmail);
        if (host == null) {
            view.displayStatus(false, "Host not found.");
            return;
        }

        Location location = locationRepository.findByHostEmail(hostEmail);
        if (location == null) {
            view.displayStatus(false, "Host location not found.");
            return;
        }

        view.displayHostLocation(host, location);

        Result<List<Reservation>> hostResResult = reservationService.findByHostEmail(hostEmail);
        if (hostResResult.isSuccess()) {
            LocalDate today = LocalDate.now();

            for (Reservation r : hostResResult.getPayload()) {
                LocalDate resStart = LocalDate.parse(r.getStart_date());
                if (resStart.isAfter(today)) {
                    User guest = userRepository.findById(r.getGuest_user_id());
                    if (guest != null) {
                        view.displayReservationLine(r, guest);
                    }
                }
            }
        }

        LocalDate start = view.readStartDate();
        LocalDate end = view.readEndDate();

        Reservation preview = new Reservation();
        preview.setStart_date(start.toString());
        preview.setEnd_date(end.toString());
        preview.calculateTotal(location.getStandard_rate(), location.getWeekend_rate());

        view.displaySummary(start, end, preview.getTotal());
        boolean confirm = view.confirmReservation();

        if (!confirm) {
            view.displayStatus(false, "Reservation was not created.");
            return;
        }

        Result<Reservation> bookResult = reservationService.book(guestEmail, hostEmail, start, end);

        if (!bookResult.isSuccess()) {
            view.displayStatus(false, bookResult.getErrorMessages());
            return;
        }

        Reservation saved = bookResult.getPayload();

        view.displayHeader("Success");
        view.displayStatus(true, String.format("Reservation %s created.", saved.getId()));
    }
    private void updateReservation() {
        view.displayHeader("Edit a Reservation");

        int reservationId = view.readReservationId();
        String guestEmail = view.readGuestEmail();
        String hostEmail = view.readHostEmail();

        LocalDate start = view.readStartDate();
        LocalDate end = view.readEndDate();

        Result<Reservation> result = reservationService.update(reservationId, guestEmail, hostEmail, start, end);

        if (!result.isSuccess()) {
            view.displayStatus(false, result.getErrorMessages());
            return;
        }

        Reservation updated = result.getPayload();

        view.displaySummary(start, end, updated.getTotal());

        boolean confirm = view.confirmReservation();
        if (!confirm) {
            view.displayStatus(false, "Reservation was not updated.");
            return;
        }

        view.displayStatus(true, String.format("Reservation %s updated.", updated.getId()));
    }
    private void deleteReservation() {
        view.displayHeader("Cancel a Reservation");

        String hostEmail = view.readHostEmail();

        Result<List<Reservation>> resResult = reservationService.findByHostEmail(hostEmail);

        if (!resResult.isSuccess()) {
            view.displayStatus(false, resResult.getErrorMessages());
            return;
        }

        List<Reservation> all = resResult.getPayload();

        LocalDate today = LocalDate.now();
        int futureCount = 0;

        for (Reservation r : all) {
            LocalDate start = LocalDate.parse(r.getStart_date());
            if (start.isAfter(today)) {
                User guest = reservationService.findUserById(r.getGuest_user_id());
                if (guest != null) {
                    view.displayReservationLine(r, guest);
                }
                futureCount++;
            }
        }

        if (futureCount == 0) {
            view.displayStatus(false, "Host has no future reservations to cancel.");
            return;
        }

        int reservationId = view.readReservationId();

        boolean confirm = view.confirmReservation();
        if (!confirm) {
            view.displayStatus(false, "Reservation was not canceled.");
            return;
        }

        Result<Reservation> deleteResult = reservationService.deleteByHost(hostEmail, reservationId);

        if (!deleteResult.isSuccess()) {
            view.displayStatus(false, deleteResult.getErrorMessages());
            return;
        }

        view.displayStatus(true, String.format("Reservation %s canceled.", reservationId));
    }
}
