package learn.foraging.domain;

import learn.foraging.data.ItemRepositoryDouble;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static learn.foraging.TestHelper.makeResult;
import static org.junit.jupiter.api.Assertions.*;

class ItemServiceTest {

    ItemService service = new ItemService(new ItemRepositoryDouble());

    @Test
    void shouldNotAddNullItem() {
        Result<Item> expected = makeResult("Item must not be null.", null);
        Result<Item> actual = service.add(null);
        assertEquals(expected, actual);
    }

    @Test
    void shouldNotAddNullName() {
        Item arg = new Item(0, null, Category.EDIBLE, new BigDecimal("5.00"));
        Result<Item> expected = makeResult("Item name is required.", null);
        Result<Item> actual = service.add(arg);
        assertEquals(expected, actual);
    }

    @Test
    void shouldNotAddBlankName() {
        Item arg = new Item(0, "   \t\n", Category.EDIBLE, new BigDecimal("5.00"));
        Result<Item> expected = makeResult("Item name is required.", null);
        Result<Item> actual = service.add(arg);
        assertEquals(expected, actual);
    }

    @Test
    void shouldNotAddNullDollars() {
        Item arg = new Item(0, "Test Item", Category.EDIBLE, null);
        Result<Item> expected = makeResult("$/Kg is required.", null);
        Result<Item> actual = service.add(arg);
        assertEquals(expected, actual);
    }

    @Test
    void shouldNotAddNegativeDollars() {
        Item arg = new Item(0, "Test Item", Category.EDIBLE, new BigDecimal("-5.00"));
        Result<Item> expected = makeResult("$/Kg must be between 0.00 and 7500.00.", null);
        Result<Item> actual = service.add(arg);
        assertEquals(expected, actual);
    }

    @Test
    void shouldNotAddTooLargeDollars() {
        Item arg = new Item(0, "Test Item", Category.EDIBLE, new BigDecimal("9999.00"));
        Result<Item> expected = makeResult("$/Kg must be between 0.00 and 7500.00.", null);
        Result<Item> actual = service.add(arg);
        assertEquals(expected, actual);
    }

    @Test
    void shouldAdd() {
        Item arg = new Item(0, "Test Item", Category.EDIBLE, new BigDecimal("5.00"));
        Result<Item> expected = makeResult(null, arg);
        Result<Item> actual = service.add(arg);
        assertEquals(expected, actual);
    }

    @Test
    void shouldUpdate() {
        Item item = new Item(1, "Updated Item", Category.EDIBLE, new BigDecimal("5.00"));
        Result<Item> result = service.update(item);

        assertTrue(result.isSuccess());
        assertEquals("Updated Item", result.getPayload().getName());
    }

    @Test
    void shouldNotUpdateNullItem() {
        Result<Item> result = service.update(null);
        assertFalse(result.isSuccess());
    }

    @Test
    void shouldNotUpdateMissingItem() {
        Item missing = new Item(999, "Ghost", Category.EDIBLE, new BigDecimal("5.00"));
        Result<Item> result = service.update(missing);

        assertFalse(result.isSuccess());
        assertEquals("Item not found.", result.getErrorMessages().get(0));
    }

    @Test
    void shouldNotUpdateOverpriced() {
        Item bad = new Item(1, "Bad", Category.EDIBLE, new BigDecimal("9000"));
        Result<Item> result = service.update(bad);

        assertFalse(result.isSuccess());
    }

    @Test
    void shouldNotUpdateUnderpriced() {
        Item bad = new Item(1, "Bad", Category.EDIBLE, new BigDecimal("-1"));
        Result<Item> result = service.update(bad);

        assertFalse(result.isSuccess());
    }
}