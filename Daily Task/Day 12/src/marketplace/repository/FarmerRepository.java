
package marketplace.repository;

import marketplace.model.Farmer;
import java.util.*;

public class FarmerRepository {
    private final Map<Integer, Farmer> farmers = new HashMap<>();

    public void save(Farmer farmer) {
        if (farmers.containsKey(farmer.getId())) {
            throw new IllegalArgumentException("Farmer already exists");
        }
        farmers.put(farmer.getId(), farmer);
    }

    public Optional<Farmer> findById(int id) {
        return Optional.ofNullable(farmers.get(id));
    }

    public List<Farmer> findAll() {
        return new ArrayList<>(farmers.values());
    }
}
