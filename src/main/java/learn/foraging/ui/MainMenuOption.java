package learn.foraging.ui;

public enum MainMenuOption {

    EXIT("Exit"),
    VIEW_RESERVATIONS_FOR_HOST_LOCATION("View Reservations for Host Location"),
    MAKE_RESERVATION("Make a Reservation"),
    UPDATE_RESERVATION("Update a Reservation"),
    DELETE_RESERVATION("Delete Reservation");

    private final String message;

    MainMenuOption(String message) {
        this.message = message;
    }

    public String getMessage() {
        return message;
    }
}