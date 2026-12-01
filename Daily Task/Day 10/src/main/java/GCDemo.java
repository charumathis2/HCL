
import java.util.ArrayList;
import java.util.List;

public class GCDemo {
    public static void main(String[] args) {
        for (int i = 0; i < 10; i++) {
            List<byte[]> data = new ArrayList<>();

            for (int j = 0; j < 100; j++) {
                data.add(new byte[1024 * 100]);
            }

            System.out.println("Completed batch: " + (i + 1));
        }

        System.out.println("GC experiment completed.");
    }
}
