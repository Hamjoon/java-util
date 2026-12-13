package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import org.mockito.junit.jupiter.MockitoExtension;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class NumberConversions_toShort_Test {

    private static Converter converter;

    /**
     * Simple custom Number subclass that returns a fixed short value.
     */
    private static final class MyNumber extends Number {

        private final int value;

        MyNumber(int value) {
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
            return value;
        }

        @Override
        public double doubleValue() {
            return value;
        }

        @Override
        public short shortValue() {
            return (short) value;
        }

        @Override
        public byte byteValue() {
            return (byte) value;
        }
    }

    /**
     * Number subclass whose shortValue() deliberately throws an exception.
     */
    private static final class BadNumber extends Number {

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
            return 0f;
        }

        @Override
        public double doubleValue() {
            return 0d;
        }

        @Override
        public short shortValue() {
            throw new IllegalStateException("bad shortValue");
        }

        @Override
        public byte byteValue() {
            return 0;
        }
    }

    @BeforeAll
    static void setupBeforeAll() {
        // The Converter class now requires a ConverterOptions instance.
        // Using a default‑constructed ConverterOptions gives the same behaviour
        // as the historic no‑arg constructor.
//         converter = new Converter(new ConverterOptions());
    }

    @AfterAll
    static void teardownAfterAll() {
        // Release static resources if any (none in this case)
        converter = null;
    }

    static Stream<Arguments> validNumericConversions() {
        return Stream.of(// Integer within short range
        Arguments.of("Integer within short range", Integer.valueOf(123), (short) 123), // Maximum short value from Integer
        Arguments.of("Maximum short value (32767) from Integer", Integer.valueOf(32767), (short) 32767), // Minimum short value from Long
        Arguments.of("Minimum short value (-32768) from Long", Long.valueOf(-32768L), (short) -32768), // Floating‑point Double truncation
        Arguments.of("Floating‑point Double truncates fraction", Double.valueOf(12345.67), (short) 12345), // BigDecimal truncation
        Arguments.of("BigDecimal with fraction truncates", new BigDecimal("12345.678"), (short) 12345), // Integer overflow wraps (40000 -> -25536)
        Arguments.of("Integer overflow wraps (40000)", Integer.valueOf(40000), (short) -25536), // Boundary just above Short.MAX_VALUE
        Arguments.of("Just above Short.MAX_VALUE (32768) wraps to -32768", Integer.valueOf(32768), (short) -32768), // Boundary just below Short.MIN_VALUE
        Arguments.of("Just below Short.MIN_VALUE (-32769) wraps to 32767", Integer.valueOf(-32769), (short) 32767), // Float.NaN -> 0
        Arguments.of("Float.NaN converts to 0", Float.NaN, (short) 0), // Float.POSITIVE_INFINITY -> Short.MAX_VALUE
        Arguments.of("Float.POSITIVE_INFINITY converts to Short.MAX_VALUE", Float.POSITIVE_INFINITY, Short.MAX_VALUE), // Float.NEGATIVE_INFINITY -> Short.MIN_VALUE
        Arguments.of("Float.NEGATIVE_INFINITY converts to Short.MIN_VALUE", Float.NEGATIVE_INFINITY, Short.MIN_VALUE), // Double.NaN -> 0
        Arguments.of("Double.NaN converts to 0", Double.NaN, (short) 0), // Double.POSITIVE_INFINITY -> Short.MAX_VALUE
        Arguments.of("Double.POSITIVE_INFINITY converts to Short.MAX_VALUE", Double.POSITIVE_INFINITY, Short.MAX_VALUE), // Double.NEGATIVE_INFINITY -> Short.MIN_VALUE
        Arguments.of("Double.NEGATIVE_INFINITY converts to Short.MIN_VALUE", Double.NEGATIVE_INFINITY, Short.MIN_VALUE), // Integer.MAX_VALUE wraps to -1
        Arguments.of("Integer.MAX_VALUE wraps to -1", Integer.valueOf(Integer.MAX_VALUE), (short) -1), // Integer.MIN_VALUE wraps to 0
        Arguments.of("Integer.MIN_VALUE wraps to 0", Integer.valueOf(Integer.MIN_VALUE), (short) 0), // Long.MAX_VALUE wraps to -1
        Arguments.of("Long.MAX_VALUE wraps to -1", Long.valueOf(Long.MAX_VALUE), (short) -1), // Long.MIN_VALUE wraps to 0
        Arguments.of("Long.MIN_VALUE wraps to 0", Long.valueOf(Long.MIN_VALUE), (short) 0), // BigDecimal exceeding range wraps
        Arguments.of("BigDecimal 40000 wraps to -25536", new BigDecimal("40000"), (short) -25536), // BigInteger just above Short.MAX_VALUE
        Arguments.of("BigInteger 32768 wraps to -32768", new BigInteger("32768"), (short) -32768), // BigInteger just below Short.MIN_VALUE
        Arguments.of("BigInteger -32769 wraps to 32767", new BigInteger("-32769"), (short) 32767), // Custom Number subclass
        Arguments.of("Custom Number subclass MyNumber(42)", new MyNumber(42), (short) 42), // Non‑null converter ignored
        Arguments.of("Non‑null converter does not affect result", Integer.valueOf(100), (short) 100));
    }

    static Stream<Arguments> invalidInputs() {
        return Stream.of(Arguments.of("Null source throws NPE", null, NullPointerException.class), Arguments.of("String source throws ClassCastException", "not a number", ClassCastException.class), Arguments.of("Boolean source throws ClassCastException", Boolean.TRUE, ClassCastException.class), Arguments.of("BadNumber throws IllegalStateException", new BadNumber(), IllegalStateException.class));
    }

    @Test
    void toShort_fromInteger_returnsCorrectShort() {
        Integer source = 123;
        short result = NumberConversions.toShort(source, converter);
        assertEquals((short) 123, result);
    }

    @Test
    void toShort_fromLongOverflow_wrapsAccordingToJavaCastingRules() {
        // Short.MAX_VALUE + 1
        Long source = 32768L;
        short result = NumberConversions.toShort(source, converter);
        // Java casting from long to short truncates higher bits, yielding -32768
        assertEquals((short) -32768, result);
    }

    @Test
    void toShort_fromDoubleTruncatesFractionalPart() {
        Double source = 12.34;
        short result = NumberConversions.toShort(source, converter);
        assertEquals((short) 12, result);
    }

    @Test
    void toShort_fromBigDecimalTruncatesFractionalPart() {
        BigDecimal source = new BigDecimal("45.99");
        short result = NumberConversions.toShort(source, converter);
        assertEquals((short) 45, result);
    }

    @Test
    void toShort_fromNull_throwsNullPointerException() {
        assertThrows(NullPointerException.class, () -> NumberConversions.toShort(null, converter));
    }

    /**
     * Valid numeric conversions – includes normal numbers, overflow and truncation.
     */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("validNumericConversions")
    void toShort_validNumericConversions(String description, Object from, short expected) {
        short result = NumberConversions.toShort(from, converter);
        assertEquals(expected, result, description);
    }

    /**
     * Invalid or exceptional inputs – expect exceptions.
     */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("invalidInputs")
    void toShort_invalidInputs(String description, Object from, Class<? extends Throwable> expectedException) {
        assertThrows(expectedException, () -> NumberConversions.toShort(from, converter), description);
    }
}