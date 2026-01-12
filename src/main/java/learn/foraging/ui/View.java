package learn.foraging.ui;

import learn.foraging.models.Location;
import learn.foraging.models.Reservation;
import learn.foraging.models.User;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class View {

    private final ConsoleIO io;
    private static final DateTimeFormatter OUT_DATE = DateTimeFormatter.ofPattern("MM/dd/yyyy");

    public View(ConsoleIO io) {
        this.io = io;
    }

    public MainMenuOption selectMainMenuOption() {
        displayHeader("Main Menu");

        MainMenuOption[] values = MainMenuOption.values();
        for (int i = 0; i < values.length; i++) {
            io.printf("%s. %s%n", i, values[i].getMessage());
        }
        String msg = String.format("Select [0-%s]: ", values.length - 1);
        int index = io.readInt(msg, 0, values.length - 1);
        io.println();
        return values[index];
    }

    public String readHostEmail() {
        return io.readRequiredString("Host Email: ").trim();
    }

    public void enterToContinue() {
        io.readString("Press [Enter] to continue.");
    }

    public void displayHeader(String message) {
        io.println("");
        io.println(message);
        io.println("=".repeat(message.length()));
    }

    public void displayException(Exception ex) {
        displayHeader("A critical error occurred:");
        io.println(ex.getMessage());
    }
    public int readReservationId() {
        return io.readInt("Reservation ID: ");
    }

    public void displayStatus(boolean success, String message) {
        displayStatus(success, List.of(message));
    }

    public void displayStatus(boolean success, List<String> messages) {
        displayHeader(success ? "Success" : "Error");
        for (String message : messages) {
            io.println(message);
        }
    }

    public void displayHostLocation(User host, Location location) {

        // Example output:
        // Charon
        // 5095 Butterfield Avenue
        // Tampa, FL 33694
        // =================
        io.println(host.getLast_name());
        io.println(location.getAddress());

        io.printf("%s %s%n",
                location.getCity(),
                location.getPostal_code());

        io.println("=================");
    }
    public void displayReservationLine(Reservation reservation, User guest) {

        // "ID: 8, 08/12/2020 - 08/18/2020, Guest: Carncross, Tremain, Email: tcarncross2@gmail.com"
        String start = formatDate(reservation.getStart_date());
        String end = formatDate(reservation.getEnd_date());

        io.printf("ID: %s, %s - %s, Guest: %s, %s, Email: %s%n",
                reservation.getId(),
                start,
                end,
                guest.getLast_name(),
                guest.getFirst_name(),
                guest.getEmail());
    }
    public String readGuestEmail() {
        return io.readRequiredString("Guest Email: ").trim();
    }

    public void displayMakeReservationHeader(String guestEmail, String hostEmail) {
        displayHeader("Make a Reservation");
        io.printf("Guest Email: %s%n", guestEmail);
        io.printf("Host Email: %s%n%n", hostEmail);
    }

    public LocalDate readStartDate() {
        return io.readLocalDate("Start (MM/dd/yyyy): ");
    }

    public LocalDate readEndDate() {
        return io.readLocalDate("End (MM/dd/yyyy): ");
    }

    public void displaySummary(LocalDate start, LocalDate end, java.math.BigDecimal total) {
        displayHeader("Summary");
        io.printf("Start: %s%n", start.format(OUT_DATE));
        io.printf("End %s%n", end.format(OUT_DATE));
        io.printf("Total: $%s%n", total.setScale(2)); // ensures 2 decimals
    }

    public boolean confirmReservation() {
        return io.readBoolean("Is this okay? [y/n]: ");
    }
    private String formatDate(String isoDate) {
        // reservation stores String; DB likely returns yyyy-MM-dd
        // convert to MM/dd/yyyy for display
        LocalDate date = LocalDate.parse(isoDate);
        return date.format(OUT_DATE);
    }
}
