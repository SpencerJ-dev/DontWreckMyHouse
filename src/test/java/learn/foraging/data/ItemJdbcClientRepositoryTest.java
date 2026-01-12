package learn.foraging.data;

import learn.foraging.DataHelper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.jdbc.core.simple.JdbcClient;

import java.math.BigDecimal;
import java.util.List;

import static learn.foraging.TestData.*;
import static org.junit.jupiter.api.Assertions.*;

class ItemJdbcClientRepositoryTest {

    static final int NEXT_ID = 5;
    JdbcClient jdbcClient = DataHelper.getJdbcClient();
    ItemJdbcClientRepository repository = new ItemJdbcClientRepository(jdbcClient);

    @BeforeEach
    void setup() {
        jdbcClient.sql("call set_known_good_state();").update();
    }

    @Test
    void shouldFindByCategoryINEDIBLE() {
        List<Item> expected = List.of(INEDIBLE);
        List<Item> actual = repository.findByCategory(Category.INEDIBLE);
        assertEquals(expected, actual);
    }

    @Test
    void shouldFindByCategoryMEDICINAL() {
        List<Item> expected = List.of(MEDICINAL);
        List<Item> actual = repository.findByCategory(Category.MEDICINAL);
        assertEquals(expected, actual);
    }

    @Test
    void shouldFindById1() {
        Item expected = EDIBLE;
        Item actual = repository.findById(1);
        assertEquals(expected, actual);
    }

    @Test
    void shouldNotFindById15() {
        Item actual = repository.findById(15);
        assertNull(actual);
    }

    @Test
    void shouldAdd() {
        Item arg = new Item(0, "New", Category.EDIBLE, new BigDecimal("5.00"));
        Item expected = new Item(NEXT_ID, "New", Category.EDIBLE, new BigDecimal("5.00"));
        Item actual = repository.add(arg);
        assertEquals(expected, actual);

        actual = repository.findById(NEXT_ID);
        assertEquals(expected, actual);
    }

    @Test
    void shouldNotAddInedibleNotZero() {
        Item arg = new Item(0, "Don't eat me", Category.INEDIBLE, new BigDecimal("50.00"));
        Item actual = repository.add(arg);
        assertNull(actual);
    }

    @Test
    void shouldNotAddPoisonousNonZero() {
        Item arg = new Item(0, "Don't eat me", Category.POISONOUS, new BigDecimal("50.00"));
        Item actual = repository.add(arg);
        assertNull(actual);
    }

    @Test
    void shouldAddInedibleItemWithZeroPrice() {
        Item arg = new Item(0, "Don't eat me", Category.INEDIBLE, new BigDecimal("0"));
        Item actual = repository.add(arg);
        assertNotNull(actual);
    }

    @Test
    void shouldAddPoisonousItemWithZeroPrice() {
        Item arg = new Item(0, "Don't eat me", Category.POISONOUS, new BigDecimal("0"));
        Item actual = repository.add(arg);
        assertNotNull(actual);
    }

    @Test
    void shouldUpdate() {
        Item existing = repository.findById(1);
        assertNotNull(existing);

        existing.setName("Updated Name");
        existing.setDollarPerKilogram(new BigDecimal("25.00"));

        Item result = repository.update(existing);
        assertNotNull(result);
        assertEquals("Updated Name", result.getName());
        assertEquals(new BigDecimal("25.00"), result.getDollarPerKilogram());

        Item reloaded = repository.findById(1);
        assertEquals("Updated Name", reloaded.getName());
        assertEquals(new BigDecimal("25.00"), reloaded.getDollarPerKilogram());
    }

    @Test
    void shouldNotUpdateMissingItem() {
        Item missing = new Item(999, "Ghost", Category.EDIBLE, new BigDecimal("5.00"));
        Item result = repository.update(missing);
        assertNull(result);
    }
}