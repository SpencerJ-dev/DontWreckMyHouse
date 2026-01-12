package learn.foraging.data;

import learn.foraging.models.Location;

public interface LocationRepository {
    Location findById(int locationId);
    Location findByHostEmail(String hostEmail);
    Location findByUserId(int userId);
}
