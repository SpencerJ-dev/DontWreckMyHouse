package learn.foraging.models;

import java.util.Objects;

public class Location {
    private int location_id;
    private int user_id;
    private String address;
    private String city;
    private String postal_code;
    private int state_id;
    private int standard_rate;
    private int weekend_rate;

    public Location(){

    }
    public Location(int location_id, int user_id, String address, String city, String postal_code, int state_id, int standard_rate, int weekend_rate) {
        this.location_id = location_id;
        this.user_id = user_id;
        this.address = address;
        this.city = city;
        this.postal_code = postal_code;
        this.state_id = state_id;
        this.standard_rate = standard_rate;
        this.weekend_rate = weekend_rate;
    }

    public int getLocation_id() {
        return location_id;
    }

    public int getUser_id() {
        return user_id;
    }

    public String getAddress() {
        return address;
    }

    public String getCity() {
        return city;
    }

    public String getPostal_code() {
        return postal_code;
    }

    public int getState_id() {
        return state_id;
    }

    public int getStandard_rate() {
        return standard_rate;
    }

    public int getWeekend_rate() {
        return weekend_rate;
    }
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;

        Location location = (Location) o;

        if (location_id != location.location_id) return false;
        if (user_id != location.user_id) return false;
        if (state_id != location.state_id) return false;
        if (standard_rate != location.standard_rate) return false;
        if (weekend_rate != location.weekend_rate) return false;
        if (!Objects.equals(address, location.address)) return false;
        if (!Objects.equals(city, location.city)) return false;
        return Objects.equals(postal_code, location.postal_code);
    }

    @Override
    public int hashCode() {
        int result = location_id;
        result = 31 * result + Integer.hashCode(user_id);
        result = 31 * result + (address != null ? address.hashCode() : 0);
        result = 31 * result + (city != null ? city.hashCode() : 0);
        result = 31 * result + (postal_code != null ? postal_code.hashCode() : 0);
        result = 31 * result + Integer.hashCode(state_id);
        result = 31 * result + Integer.hashCode(standard_rate);
        result = 31 * result + Integer.hashCode(weekend_rate);
        return result;
    }
}
