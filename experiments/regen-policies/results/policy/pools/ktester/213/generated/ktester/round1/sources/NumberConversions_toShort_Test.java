package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.math.BigDecimal;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.math.BigInteger;
import java.time.Instant;
import java.util.Date;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class NumberConversions_toShort_Test {

    /**
     * The Converter is a required argument for the static method, but the implementation does not use it.
     *  We therefore provide a mock to keep the test lightweight.
     */
    @Mock
    Converter mockConverter;

    private static Stream<Arguments> validNumberConversions() {
        return Stream.of(Arguments.of("Directly pass a Short instance; should return the same short value.", Short.valueOf((short) 123), null, (short) 123), Arguments.of("Pass an Integer within short range; shortValue() truncates correctly.", Integer.valueOf(321), null, (short) 321), Arguments.of("Pass a Long outside short range; shortValue() wraps according to two's‑complement overflow.", Long.valueOf(40000L), null, (short) 40000L), Arguments.of("Pass a Double; fractional part is discarded by shortValue().", Double.valueOf(12.99), null, (short) 12), Arguments.of("Pass a BigDecimal equal to Short.MIN_VALUE; should return that exact value.", new BigDecimal("-32768"), null, (short) -32768), Arguments.of("Pass a BigInteger equal to Short.MAX_VALUE; should return that exact value.", new BigInteger("32767"), null, (short) 32767));
    }

    private static Stream<Arguments> invalidNonNumberInputs() {
        return Stream.of(Arguments.of("Pass a String; method casts to Number and should throw ClassCastException.", "not a number", null, ClassCastException.class), Arguments.of("Pass a Date object (not a Number); expect ClassCastException.", Date.from(Instant.now()), null, ClassCastException.class), Arguments.of("Pass a generic Object; should result in ClassCastException.", new Object(), null, ClassCastException.class));
    }

    private static Stream<Arguments> nullHandling() {
        return Stream.of(Arguments.of("Pass null as the source object; casting null to Number triggers NullPointerException.", null, null, NullPointerException.class, null), Arguments.of("Converter argument is unused; passing null should not affect successful conversion.", Integer.valueOf(10), null, null, (short) 10));
    }

    private static Stream<Arguments> overflowAndWrapAround() {
        return Stream.of(Arguments.of("Integer just above Short.MAX_VALUE; shortValue() wraps to Short.MIN_VALUE.", Integer.valueOf(32768), null, (short) -32768), Arguments.of("Integer just below Short.MIN_VALUE; shortValue() wraps to Short.MAX_VALUE.", Integer.valueOf(-32769), null, (short) 32767), Arguments.of("Long value 0xFFFF wraps to -1 when narrowed to short.", Long.valueOf(65535L), null, (short) -1), Arguments.of("BigInteger equal to 2^16 wraps to 0 after short conversion.", new BigInteger("65536"), null, (short) 0), Arguments.of("BigDecimal just over 2^16 with fractional part; truncates then wraps to 1.", new BigDecimal("65537.9"), null, (short) 1));
    }

    private static Stream<Arguments> primitiveAndWrapper() {
        return Stream.of(Arguments.of("Byte value within short range; should be returned unchanged.", Byte.valueOf((byte) 100), null, (short) 100), Arguments.of("Float with fractional part; shortValue() discards fraction.", Float.valueOf(123.45f), null, (short) 123), Arguments.of("AtomicInteger implements Number; conversion should use its shortValue().", new AtomicInteger(200), null, (short) 200), Arguments.of("AtomicLong value outside short range; same wrap‑around as a plain Long.", new AtomicLong(40000L), null, (short) 40000L));
    }

    private static Stream<Arguments> specialFloatingPoint() {
        return Stream.of(Arguments.of("NaN converts to 0 when cast to a short.", Double.valueOf(Double.NaN), null, (short) 0), Arguments.of("Float NaN also converts to 0.", Float.valueOf(Float.NaN), null, (short) 0));
    }

    private static Stream<Arguments> nonNullConverter() {
        // The Converter constructor requires a ConverterOptions argument; we pass null because the
        // implementation under test does not use the Converter instance.
        return Stream.of(Arguments.of("Converter instance is supplied but not used; conversion should still succeed.", Integer.valueOf(55), new Converter(null), (short) 55));
    }

    private static Stream<Arguments> customNumberSubclass() {
        Number custom = new Number() {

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
                return 42;
            }
        };
        return Stream.of(Arguments.of("Anonymous Number subclass overrides shortValue(); method should return that value.", custom, null, (short) 42));
    }

    private static Stream<Arguments> exceptionFromNumberImplementation() {
        Number illegalState = new Number() {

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
                throw new IllegalStateException("shortValue failure");
            }
        };
        Number runtime = new Number() {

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
                throw new RuntimeException("generic failure");
            }
        };
        return Stream.of(Arguments.of("Custom Number subclass throws IllegalStateException from shortValue(); should propagate.", illegalState, null, IllegalStateException.class), Arguments.of("Custom Number throws RuntimeException; verifies that any unchecked exception is not swallowed.", runtime, null, RuntimeException.class));
    }

    @Test
    void toShort_withInteger_returnsCorrectShort() {
        // given
        Integer source = 123;
        // when
        short result = NumberConversions.toShort(source, mockConverter);
        // then
        assertEquals((short) 123, result);
    }

    @Test
    void toShort_withLongOverflow_returnsTruncatedShort() {
        // given
        // exceeds Short.MAX_VALUE
        Long source = 40_000L;
        // when
        short result = NumberConversions.toShort(source, mockConverter);
        // then
        // Java truncates to low 16 bits
        assertEquals((short) 40_000L, result);
    }

    @Test
    void toShort_withDoubleTruncatesFraction() {
        // given
        Double source = 12.9;
        // when
        short result = NumberConversions.toShort(source, mockConverter);
        // then
        assertEquals((short) 12, result);
    }

    @Test
    void toShort_withBigDecimalReturnsExactValue() {
        // given
        BigDecimal source = new BigDecimal("7");
        // when
        short result = NumberConversions.toShort(source, mockConverter);
        // then
        assertEquals((short) 7, result);
    }

    @Test
    void toShort_withNull_throwsNullPointerException() {
        // given
        Object source = null;
        // when / then
        assertThrows(NullPointerException.class, () -> NumberConversions.toShort(source, mockConverter));
    }

    @Test
    void toShort_withNonNumber_throwsClassCastException() {
        // given
        String source = "not-a-number";
        // when / then
        assertThrows(ClassCastException.class, () -> NumberConversions.toShort(source, mockConverter));
    }

    @ParameterizedTest(name = "[Valid] {0}")
    @MethodSource("validNumberConversions")
    void toShort_validNumberConversions(String description, Object from, Converter converter, short expected) {
        // when
        short result = NumberConversions.toShort(from, converter);
        // then
        assertEquals(expected, result, description);
    }

    @ParameterizedTest(name = "[Invalid] {0}")
    @MethodSource("invalidNonNumberInputs")
    void toShort_invalidNonNumberInputs(String description, Object from, Converter converter, Class<? extends Throwable> expectedException) {
        // then
        assertThrows(expectedException, () -> NumberConversions.toShort(from, converter), description);
    }

    @ParameterizedTest(name = "[Null] {0}")
    @MethodSource("nullHandling")
    void toShort_nullHandling(String description, Object from, Converter converter, Class<? extends Throwable> expectedException, Short expectedValue) {
        if (expectedException != null) {
            assertThrows(expectedException, () -> NumberConversions.toShort(from, converter), description);
        } else {
            short result = NumberConversions.toShort(from, converter);
            assertEquals(expectedValue.shortValue(), result, description);
        }
    }

    @ParameterizedTest(name = "[Overflow] {0}")
    @MethodSource("overflowAndWrapAround")
    void toShort_overflowAndWrapAround(String description, Object from, Converter converter, short expected) {
        short result = NumberConversions.toShort(from, converter);
        assertEquals(expected, result, description);
    }

    @ParameterizedTest(name = "[Primitive/Wrapper] {0}")
    @MethodSource("primitiveAndWrapper")
    void toShort_primitiveAndWrapper(String description, Object from, Converter converter, short expected) {
        short result = NumberConversions.toShort(from, converter);
        assertEquals(expected, result, description);
    }

    @ParameterizedTest(name = "[Special FP] {0}")
    @MethodSource("specialFloatingPoint")
    void toShort_specialFloatingPoint(String description, Object from, Converter converter, short expected) {
        short result = NumberConversions.toShort(from, converter);
        assertEquals(expected, result, description);
    }

    @ParameterizedTest(name = "[Non‑null Converter] {0}")
    @MethodSource("nonNullConverter")
    void toShort_nonNullConverter(String description, Object from, Converter converter, short expected) {
        short result = NumberConversions.toShort(from, converter);
        assertEquals(expected, result, description);
    }

    @ParameterizedTest(name = "[Custom Number] {0}")
    @MethodSource("customNumberSubclass")
    void toShort_customNumberSubclass(String description, Object from, Converter converter, short expected) {
        short result = NumberConversions.toShort(from, converter);
        assertEquals(expected, result, description);
    }

    @ParameterizedTest(name = "[Exception from Number] {0}")
    @MethodSource("exceptionFromNumberImplementation")
    void toShort_exceptionFromNumberImplementation(String description, Object from, Converter converter, Class<? extends Throwable> expectedException) {
        assertThrows(expectedException, () -> NumberConversions.toShort(from, converter), description);
    }
}
