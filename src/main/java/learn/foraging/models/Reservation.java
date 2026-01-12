package learn.foraging.models;

import java.math.BigDecimal;
import java.util.Objects;
import java.math.BigDecimal;
import java.time.DayOfWeek;
import java.time.LocalDate;

public class Reservation {
    private int id;
    private int location_id;
    private int guest_user_id;
    private String start_date;
    private String end_date;
    private BigDecimal total;

    public Reservation() {
    }

    public Reservation(int id, int location_id, int guest_user_id, String start_date, String end_date, BigDecimal total) {
        this.id = id;
        this.location_id = location_id;
        this.guest_user_id = guest_user_id;
        this.start_date = start_date;
        this.end_date = end_date;
        this.total = total;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getLocation_id() {
        return location_id;
    }

    public void setLocation_id(int location_id) {
        this.location_id = location_id;
    }

    public int getGuest_user_id() {
        return guest_user_id;
    }

    public void setGuest_user_id(int guest_user_id) {
        this.guest_user_id = guest_user_id;
    }

    public String getStart_date() {
        return start_date;
    }

    public void setStart_date(String start_date) {
        this.start_date = start_date;
    }

    public String getEnd_date() {
        return end_date;
    }

    public void setEnd_date(String end_date) {
        this.end_date = end_date;
    }

    public BigDecimal getTotal() {
        return total;
    }

    public void setTotal(BigDecimal total) {
        this.total = total;
    }

//    public BigDecimal getValue() {
//        if (item == null || item.getDollarPerKilogram() == null) {
//            return BigDecimal.ZERO;
//        }
//        return item.getDollarPerKilogram().multiply(kilograms);
//    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;

        Reservation reservation = (Reservation) o;

        if (id != reservation.id) return false;
        if (!Objects.equals(location_id, reservation.location_id)) return false;
        if (!Objects.equals(guest_user_id, reservation.guest_user_id)) return false;
        if (!Objects.equals(start_date, reservation.start_date)) return false;
        if (!Objects.equals(end_date, reservation.end_date)) return false;
        return Objects.equals(total, reservation.total);
    }

    @Override
    public int hashCode() {
        int result = id;
        result = 31 * result + Integer.hashCode(location_id);
        result = 31 * result + Integer.hashCode(guest_user_id);
        result = 31 * result + (start_date != null ? start_date.hashCode() : 0);
        result = 31 * result + (end_date != null ? end_date.hashCode() : 0);
        result = 31 * result + (total != null ? total.hashCode() : 0);
        return result;
    }
    public void calculateTotal(int standardRate, int weekendRate) {

        LocalDate start = LocalDate.parse(start_date);
        LocalDate end = LocalDate.parse(end_date);

        BigDecimal total = BigDecimal.ZERO;

        for (LocalDate date = start; date.isBefore(end); date = date.plusDays(1)) {

            DayOfWeek day = date.getDayOfWeek();

            if (day == DayOfWeek.SATURDAY || day == DayOfWeek.SUNDAY) {
                total = total.add(BigDecimal.valueOf(weekendRate));
            } else {
                total = total.add(BigDecimal.valueOf(standardRate));
            }
        }

        this.total = total;
    }
}
