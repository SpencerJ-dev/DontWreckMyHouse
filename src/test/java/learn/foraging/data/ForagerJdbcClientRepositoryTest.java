package learn.foraging.data;

import learn.foraging.DataHelper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.jdbc.core.simple.JdbcClient;

import java.util.List;

import static learn.foraging.TestData.*;
import static org.junit.jupiter.api.Assertions.*;

class ForagerJdbcClientRepositoryTest {
    static final int NEXT_ID = 3;
    JdbcClient jdbcClient = DataHelper.getJdbcClient();
    ForagerJdbcClientRepository repository = new ForagerJdbcClientRepository(jdbcClient);

    @BeforeEach
    void setup() {
        jdbcClient.sql("call set_known_good_state();").update();
    }

    @Test
    void shouldFindByLastNameLa() {
        List<Forager> expected = List.of(
                FORAGER_ONE,
                FORAGER_TWO
        );
        List<Forager> actual = repository.findByLastName("La");
        assertEquals(expected, actual);
    }

    @Test
    void shouldNotFindByLastNameX() {
        List<Forager> expected = List.of();
        List<Forager> actual = repository.findByLastName("X");
        assertEquals(expected, actual);
    }

    @Test
    void shouldFindByState() {
        List<Forager> result = repository.findByState("OR");

        assertNotNull(result);
        assertEquals(1, result.size());
        Forager forager = result.get(0);
        assertEquals("First 1", forager.getFirstName());
        assertEquals("Last 1", forager.getLastName());
        assertEquals("OR", forager.getState());
    }
    @Test
   void shouldAdd() {
        Forager arg = new Forager(0,"Spencer","Johnson","NJ");
        Forager expected = new Forager(NEXT_ID,"Spencer","Johnson","NJ");

        Forager actual = repository.add(arg);
        assertEquals(expected, actual);

        actual = repository.findById(NEXT_ID);
        assertEquals(expected, actual);
    }
}