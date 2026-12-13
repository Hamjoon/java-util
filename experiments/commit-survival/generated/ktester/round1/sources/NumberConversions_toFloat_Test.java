package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.math.BigDecimal;
import static org.junit.jupiter.api.Assertions.*;
import java.math.BigInteger;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class NumberConversions_toFloat_Test {

    /**
     * The Converter dependency is not used by the method under test, but it must be supplied.
     */
    @Mock
    Converter converter;

    /**
     * Simple subclass that returns a fixed float value.
     */
    private static final class NumberSubclass extends Number {

        private final int value;

        NumberSubclass(int value) {
            this.value = value;
        }

        @Override
        public int intValue() {
            return value;
        }

        @Override
        public long longValue() {
            return value;
        }

        @Override
        public float floatValue() {
            return (float) value;
        }

        @Override
        public double doubleValue() {
            return value;
        }
    }

    /**
     * Subclass whose floatValue() throws IllegalStateException.
     */
    private static final class ExceptionNumber extends Number {

        @Override
        public int intValue() {
            return 0;
        }

        @Override
        public long longValue() {
            return 0L;
        }

        @Override
        public float floatValue() {
            throw new IllegalStateException("forced");
        }

        @Override
        public double doubleValue() {
            return 0.0;
        }
    }

    /**
     * Subclass whose floatValue() throws NullPointerException.
     */
    private static final class NullPointerExceptionNumber extends Number {

        @Override
        public int intValue() {
            return 0;
        }

        @Override
        public long longValue() {
            return 0L;
        }

        @Override
        public float floatValue() {
            throw new NullPointerException("forced");
        }

        @Override
        public double doubleValue() {
            return 0.0;
        }
    }

    /**
     * Subclass whose floatValue() throws ArithmeticException.
     */
    private static final class ArithmeticExceptionNumber extends Number {

        @Override
        public int intValue() {
            return 0;
        }

        @Override
        public long longValue() {
            return 0L;
        }

        @Override
        public float floatValue() {
            throw new ArithmeticException("forced");
        }

        @Override
        public double doubleValue() {
            return 0.0;
        }
    }

    /**
     * Subclass whose floatValue() throws UnsupportedOperationException.
     */
    private static final class UnsupportedOperationExceptionNumber extends Number {

        @Override
        public int intValue() {
            return 0;
        }

        @Override
        public long longValue() {
            return 0L;
        }

        @Override
        public float floatValue() {
            throw new UnsupportedOperationException("forced");
        }

        @Override
        public double doubleValue() {
            return 0.0;
        }
    }

    /**
     * Subclass whose floatValue() throws a generic RuntimeException.
     */
    private static final class RuntimeExceptionNumber extends Number {

        @Override
        public int intValue() {
            return 0;
        }

        @Override
        public long longValue() {
            return 0L;
        }

        @Override
        public float floatValue() {
            throw new RuntimeException("forced");
        }

        @Override
        public double doubleValue() {
            return 0.0;
        }
    }

    @Test
    void toFloat_givenInteger_returnsFloatValue() {
        Integer source = 123;
        float result = NumberConversions.toFloat(source, converter);
        assertEquals(123f, result);
    }

    @Test
    void toFloat_givenLong_returnsFloatValue() {
        Long source = 123L;
        float result = NumberConversions.toFloat(source, converter);
        assertEquals(123f, result);
    }

    @Test
    void toFloat_givenFloat_returnsSameFloat() {
        Float source = 12.34f;
        float result = NumberConversions.toFloat(source, converter);
        assertEquals(12.34f, result);
    }

    @Test
    void toFloat_givenDouble_returnsFloatValue() {
        Double source = 12.34;
        float result = NumberConversions.toFloat(source, converter);
        // double → float may lose precision – we assert the expected truncated value.
        assertEquals(12.34f, result);
    }

    @Test
    void toFloat_givenBigDecimal_returnsFloatValue() {
        BigDecimal source = new BigDecimal("123.456");
        float result = NumberConversions.toFloat(source, converter);
        assertEquals(123.456f, result);
    }

    @Test
    void toFloat_givenZero_returnsZero() {
        Integer source = 0;
        float result = NumberConversions.toFloat(source, converter);
        assertEquals(0f, result);
    }

    @Test
    void toFloat_givenNegativeNumber_returnsNegativeFloat() {
        Integer source = -42;
        float result = NumberConversions.toFloat(source, converter);
        assertEquals(-42f, result);
    }

    @Test
    void toFloat_givenNonNumber_throwsClassCastException() {
        String source = "not a number";
        assertThrows(ClassCastException.class, () -> NumberConversions.toFloat(source, converter));
    }

    @Test
    void toFloat_givenNull_throwsNullPointerException() {
        assertThrows(NullPointerException.class, () -> NumberConversions.toFloat(null, converter));
    }

    @Test
    void toFloat_givenLongExceedingIntRange_returnsApproximation() {
        // exceeds int range
        Long source = 1_234_567_890_123L;
        float result = NumberConversions.toFloat(source, converter);
        // Expected float approximation per JSON: 1234567900000.0f
        assertEquals(1_234_567_900_000.0f, result);
    }

    @Test
    void toFloat_givenCustomNumberSubclass_returnsOverriddenValue() {
        NumberSubclass source = new NumberSubclass(7);
        float result = NumberConversions.toFloat(source, converter);
        assertEquals(7.0f, result);
    }

    @Test
    void toFloat_givenByte_returnsFloatValue() {
        Byte source = Byte.valueOf((byte) 127);
        float result = NumberConversions.toFloat(source, converter);
        assertEquals(127f, result);
    }

    @Test
    void toFloat_givenShort_returnsFloatValue() {
        Short source = Short.valueOf((short) -32768);
        float result = NumberConversions.toFloat(source, converter);
        assertEquals(-32768f, result);
    }

    @Test
    void toFloat_givenAtomicInteger_returnsFloatValue() {
        AtomicInteger source = new AtomicInteger(10);
        float result = NumberConversions.toFloat(source, converter);
        assertEquals(10f, result);
    }

    @Test
    void toFloat_givenAtomicLong_returnsFloatApproximation() {
        AtomicLong source = new AtomicLong(1_234_567_890_123_456_789L);
        float result = NumberConversions.toFloat(source, converter);
        // Expected approximation per JSON: 1.23456792e+18f
        assertEquals(1.23456792e+18f, result);
    }

    @Test
    void toFloat_givenBigIntegerExceedingFloatMax_returnsPositiveInfinity() {
        BigInteger source = new BigInteger("10000000000000000000000000000000000000000");
        float result = NumberConversions.toFloat(source, converter);
        assertEquals(Float.POSITIVE_INFINITY, result);
    }

    @Test
    void toFloat_givenDoubleNaN_returnsNaN() {
        Double source = Double.NaN;
        float result = NumberConversions.toFloat(source, converter);
        assertTrue(Float.isNaN(result));
    }

    @Test
    void toFloat_givenDoublePositiveInfinity_returnsPositiveInfinity() {
        Double source = Double.POSITIVE_INFINITY;
        float result = NumberConversions.toFloat(source, converter);
        assertEquals(Float.POSITIVE_INFINITY, result);
    }

    @Test
    void toFloat_givenDoubleNegativeInfinity_returnsNegativeInfinity() {
        Double source = Double.NEGATIVE_INFINITY;
        float result = NumberConversions.toFloat(source, converter);
        assertEquals(Float.NEGATIVE_INFINITY, result);
    }

    @Test
    void toFloat_givenNegativeZero_preservesSign() {
        Float source = -0.0f;
        float result = NumberConversions.toFloat(source, converter);
        // Direct equality works for -0.0f
        assertEquals(-0.0f, result);
        // Additionally verify that 1/result yields -Infinity
        assertEquals(Float.NEGATIVE_INFINITY, 1.0f / result);
    }

    @Test
    void toFloat_givenCustomNumberThatThrowsException_propagatesIllegalStateException() {
        ExceptionNumber source = new ExceptionNumber();
        assertThrows(IllegalStateException.class, () -> NumberConversions.toFloat(source, converter));
    }

    @Test
    void toFloat_givenNonNullConverter_isIgnored() {
        // The converter is mocked but never consulted.
        Converter mockConverter = mock(Converter.class);
        Integer source = 5;
        float result = NumberConversions.toFloat(source, mockConverter);
        assertEquals(5f, result);
        // Verify no interaction with the mock (method truly ignored)
        verifyNoInteractions(mockConverter);
    }

    @Test
    void toFloat_givenNumberThrowingNullPointerException_propagatesIt() {
        NullPointerExceptionNumber source = new NullPointerExceptionNumber();
        assertThrows(NullPointerException.class, () -> NumberConversions.toFloat(source, converter));
    }

    @Test
    void toFloat_givenNumberThrowingArithmeticException_propagatesIt() {
        ArithmeticExceptionNumber source = new ArithmeticExceptionNumber();
        assertThrows(ArithmeticException.class, () -> NumberConversions.toFloat(source, converter));
    }

    @Test
    void toFloat_givenNumberThrowingUnsupportedOperationException_propagatesIt() {
        UnsupportedOperationExceptionNumber source = new UnsupportedOperationExceptionNumber();
        assertThrows(UnsupportedOperationException.class, () -> NumberConversions.toFloat(source, converter));
    }

    @Test
    void toFloat_givenNumberThrowingRuntimeException_propagatesIt() {
        RuntimeExceptionNumber source = new RuntimeExceptionNumber();
        assertThrows(RuntimeException.class, () -> NumberConversions.toFloat(source, converter));
    }
}
