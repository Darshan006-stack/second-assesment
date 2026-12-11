import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

public class calcitest {

    private final calci c = new calci();

    @Test
    void testAdd() {
        assertEquals(15, c.add(10, 5));
    }

    @Test
    void testSubtract() {
        assertEquals(5, c.subtract(10, 5));
    }

    @Test
    void testMultiply() {
        assertEquals(50, c.multiply(10, 5));
    }

    @Test
    void testDivide() {
        assertEquals(2.0, c.divide(10, 5), 0.0001);
    }

    @Test
    void testDivideByZero() {
        assertThrows(ArithmeticException.class, () -> c.divide(10, 0));
    }
}
