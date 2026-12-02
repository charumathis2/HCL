
package marketplace.model;

public class Farmer extends User {

    public Farmer(int id, String name, String phone, String location) {
        super(id, name, phone, location);
    }

    @Override
    public String toString() {
        return "Farmer ID: " + getId()
                + ", Name: " + getName()
                + ", Phone: " + getPhone()
                + ", Location: " + getLocation();
    }
}
