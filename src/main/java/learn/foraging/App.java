package learn.foraging;

import learn.foraging.data.LocationJbdcRepository;
import learn.foraging.data.ReservationJbdcClientRepository;
import learn.foraging.data.UserJbdcClientRepository;
import learn.foraging.domain.ReservationService;
import learn.foraging.ui.ConsoleIO;
import learn.foraging.ui.Controller;
import learn.foraging.ui.View;
import org.springframework.jdbc.core.simple.JdbcClient;

public class App {

    public static void main(String[] args) {

        ConsoleIO io = new ConsoleIO();
        View view = new View(io);

        JdbcClient jdbcClient = DataHelper.getJdbcClient();

        ReservationJbdcClientRepository reservationRepository =
                new ReservationJbdcClientRepository(jdbcClient);

        LocationJbdcRepository locationRepository =
                new LocationJbdcRepository(jdbcClient);

        UserJbdcClientRepository userRepository =
                new UserJbdcClientRepository(jdbcClient);

        ReservationService reservationService =
                new ReservationService(reservationRepository, userRepository,locationRepository);

        Controller controller = new Controller(reservationService, locationRepository, userRepository, view);
        controller.run();
    }
}
