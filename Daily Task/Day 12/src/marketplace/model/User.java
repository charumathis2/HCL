
package marketplace.model;

public abstract class User {
    private int id;
    private String name;
    private String phone;
    private String location;

    public User(int id, String name, String phone, String location) {
        if (id <= 0 || name == null || name.isBlank()
                || phone == null || phone.isBlank()
                || location == null || location.isBlank()) {
            throw new IllegalArgumentException("Invalid user details");
        }

        this.id = id;
        this.name = name;
        this.phone = phone;
        this.location = location;
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getPhone() {
        return phone;
    }

    public String getLocation() {
        return location;
    }
}
