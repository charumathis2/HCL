import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

public class UserRepository {

    private final Map<Integer, User> users = new HashMap<>();

    public UserRepository() {
        users.put(101, new User(101, "Arun", "arun@gmail.com"));
        users.put(102, new User(102, "Priya", "priya@gmail.com"));
        users.put(103, new User(103, "Meena", "meena@gmail.com"));
    }

    public Optional<User> findById(int id) {
        return Optional.ofNullable(users.get(id));
    }
}