
public class StringBenchmark {
    public static void main(String[] args) {
        int iterations = 20000;

        long start = System.nanoTime();
        String result = "";

        for (int i = 0; i < iterations; i++) {
            result += i;
        }

        long stringTime = System.nanoTime() - start;

        start = System.nanoTime();
        StringBuilder builder = new StringBuilder();

        for (int i = 0; i < iterations; i++) {
            builder.append(i);
        }

        long builderTime = System.nanoTime() - start;

        System.out.println("String length: " + result.length());
        System.out.println("StringBuilder length: " + builder.length());
        System.out.println("String += time: "
                + stringTime / 1_000_000.0 + " ms");
        System.out.println("StringBuilder time: "
                + builderTime / 1_000_000.0 + " ms");
    }
}
