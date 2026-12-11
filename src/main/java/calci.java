/**
 * Simple calculator used for the CI pipeline demo.
 */
public class calci {

    public int add(int a, int b) {
        return a + b;
    }

    public int subtract(int a, int b) {
        return a - b;
    }

    public int multiply(int a, int b) {
        return a * b;
    }

    public double divide(int a, int b) {
        if (b == 0) {
            throw new ArithmeticException("Division by zero is not allowed");
        }
        return (double) a / b;
    }

    public static void main(String[] args) {
        calci c = new calci();
        System.out.println("10 + 5 = " + c.add(10, 5));
        System.out.println("10 - 5 = " + c.subtract(10, 5));
        System.out.println("10 * 5 = " + c.multiply(10, 5));
        System.out.println("10 / 5 = " + c.divide(10, 5));
    }
}
