package mn.edu.must.sqat;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class CalculatorTest {

    private final Calculator calc = new Calculator();

    @Test
    @DisplayName("add: эерэг тоонууд")
    void addPositive() {
        assertEquals(5, calc.add(2, 3));
    }

    @Test
    @DisplayName("add: сөрөг тоо")
    void addNegative() {
        assertEquals(-1, calc.add(2, -3));
    }

    @Test
    @DisplayName("subtract: энгийн тохиолдол")
    void subtractBasic() {
        assertEquals(4, calc.subtract(7, 3));
    }

    @Test
    @DisplayName("subtract: үр дүн сөрөг")
    void subtractNegativeResult() {
        assertEquals(-4, calc.subtract(3, 7));
    }

    @Test
    @DisplayName("multiply: эерэг тоонууд")
    void multiplyPositive() {
        assertEquals(28, calc.multiply(4, 7));
    }

    @Test
    @DisplayName("multiply: тэгээр үржих")
    void multiplyByZero() {
        assertEquals(0, calc.multiply(9, 0));
    }

    @Test
    @DisplayName("multiply: сөрөг тоо")
    void multiplyNegative() {
        assertEquals(-10, calc.multiply(2, -5));
    }

    @Test
    @DisplayName("divide: энгийн тохиолдол")
    void divideBasic() {
        assertEquals(4, calc.divide(20, 5));
    }

    @Test
    @DisplayName("divide: таслагдах хуваалт")
    void divideTruncatesTowardZero() {
        assertEquals(-3, calc.divide(-7, 2));
    }

    @Test
    @DisplayName("divide: 0-д хуваах")
    void divideByZeroThrows() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> calc.divide(1, 0));
        assertEquals("0-д хуваах боломжгүй", ex.getMessage());
    }

    @Test
    @DisplayName("multiply: int overflow")
    void multiplyOverflowThrows() {
        assertThrows(ArithmeticException.class, () -> calc.multiply(Integer.MAX_VALUE, 2));
    }

    @Test
    @DisplayName("divide: сөрөг хуваарь")
    void divideByNegative() {
        assertEquals(-3, calc.divide(7, -2));
    }

    @Test
    @DisplayName("divide: хуваагдагч 0")
    void divideZeroDividend() {
        assertEquals(0, calc.divide(0, 5));
    }

    @Test
    @DisplayName("divide: хуваарь 1 ба -1")
    void divideByOneAndMinusOne() {
        assertEquals(7, calc.divide(7, 1));
        assertEquals(-7, calc.divide(7, -1));
    }

    @Test
    @DisplayName("divide: MIN_VALUE / -1 overflow")
    void divideOverflowThrows() {
        assertThrows(ArithmeticException.class, () -> calc.divide(Integer.MIN_VALUE, -1));
    }

    @Test
    @DisplayName("percentOf: энгийн тохиолдол")
    void percentOfBasic() {
        assertEquals(25.0, calc.percentOf(50, 200), 1e-9);
    }

    @Test
    @DisplayName("percentOf: хуваарь 0")
    void percentOfZeroTotal() {
        assertEquals(0.0, calc.percentOf(50, 0), 1e-9);
    }
}
