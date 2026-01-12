package learn.foraging.models;

import java.util.Objects;

public class State {
    private int state_id;
    private String name;
    private String usps_code;

    public State(){

    }
    public State(int state_id, String name, String usps_code) {
        this.state_id = state_id;
        this.name = name;
        this.usps_code = usps_code;
    }

    public int getState_id() {
        return state_id;
    }

    public String getName() {
        return name;
    }

    public String getUsps_code() {
        return usps_code;
    }
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;

        State state = (State) o;

        if (state_id != state.state_id) return false;
        if (!Objects.equals(name, state.name)) return false;
        return Objects.equals(usps_code, state.usps_code);
    }

    @Override
    public int hashCode() {
        int result = state_id;
        result = 31 * result + (name != null ? name.hashCode() : 0);
        result = 31 * result + (usps_code != null ? usps_code.hashCode() : 0);
        return result;
    }

}
