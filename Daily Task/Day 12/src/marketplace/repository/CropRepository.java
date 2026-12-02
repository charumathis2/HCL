
package marketplace.repository;

import marketplace.model.Crop;
import java.util.*;

public class CropRepository {
    private final Map<Integer, Crop> crops = new HashMap<>();

    public void save(Crop crop) {
        crops.put(crop.getId(), crop);
    }

    public Optional<Crop> findById(int id) {
        return Optional.ofNullable(crops.get(id));
    }

    public List<Crop> findAll() {
        return new ArrayList<>(crops.values());
    }

    public boolean deleteById(int id) {
        return crops.remove(id) != null;
    }
}
