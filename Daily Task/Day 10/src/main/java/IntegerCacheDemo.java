
public class IntegerCacheDemo {
    public static void main(String[] args) {
        Integer a = 127;
        Integer b = 127;

        Integer x = 128;
        Integer y = 128;

        System.out.println("127 using == : " + (a == b));
        System.out.println("127 using equals(): " + a.equals(b));

        System.out.println("128 using == : " + (x == y));
        System.out.println("128 using equals(): " + x.equals(y));
    }
}
