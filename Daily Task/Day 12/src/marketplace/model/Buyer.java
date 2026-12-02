
package marketplace.model;

public class Buyer extends User {

    public Buyer(int id, String name, String phone, String location) {
        super(id, name, phone, location);
    }

    @Override
    public String toString() {
        return "Buyer ID: " + getId()
                + ", Name: " + getName()
                + ", Phone: " + getPhone()
                + ", Location: " + getLocation();
    }
}
