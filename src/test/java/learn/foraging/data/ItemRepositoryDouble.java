package learn.foraging.data;

import java.math.BigDecimal;
import java.util.List;

import static learn.foraging.TestData.*;

public class ItemRepositoryDouble implements ItemRepository {

    @Override
    public List<Item> findByCategory(Category category) {
        return null;
    }

    @Override
    public Item findById(int id) {
        if (id == 1) {
            return EDIBLE;
        }
        return null;
    }

    @Override
    public Item add(Item item) {
        if ((item.getCategory() == Category.INEDIBLE || item.getCategory() == Category.POISONOUS) && item.getDollarPerKilogram().compareTo(BigDecimal.ZERO) != 0) {
            return null;
        }
        return item;
    }

    @Override
    public List<Item> findAll() {
        return List.of();
    }

    @Override
    public Item update(Item item) {
        if (item.getId() == 1) {
            return item;
        }
        return null;
    }
}
