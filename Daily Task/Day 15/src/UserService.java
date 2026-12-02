
import java.util.Optional;

public class UserService {

    private final UserRepository userRepository;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    // Find user safely using Optional
    public Optional<User> findUserById(int id) {
        return userRepository.findById(id);
    }

    // Find user or throw custom exception
    public User getUserById(int id) {
        return userRepository.findById(id)
                .orElseThrow(() ->
                        new UserNotFoundException(
                                "User not found with ID: " + id
                        ));
    }

    public static void main(String[] args) {

        UserRepository repository = new UserRepository();
        UserService service = new UserService(repository);

        // Existing user
        Optional<User> user = service.findUserById(101);

        user.ifPresent(System.out::println);

        // Missing user
        try {
            User missingUser = service.getUserById(999);
            System.out.println(missingUser);
        } catch (UserNotFoundException e) {
            System.out.println("Exception: " + e.getMessage());
        }
    }
}
