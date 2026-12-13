package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.*;
import static org.mockito.Mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class NumberConversions_toLong_Test {

    /**
     * A real {@link Converter} instance – not used by the method but required for the signature.
     */
    private Converter realConverter;

    /**
     * A Mockito mock to ensure the method does not interact with the converter.
     */
    @Mock
    private Converter mockConverter;

    /**
     * A dummy {@link Converter} instance – the method under test does not use it.
     */
    private Converter dummyConverter;

    @BeforeEach
    void setupBeforeEach() {
        // The real converter is not required; a simple mock is sufficient.
        dummyConverter = mock(Converter.class);
        // Reset the injected mock to guarantee a clean state for each test.
        reset(mockConverter);
    }

    private static Stream<Arguments> provideSuccessfulConversions() {
        return Stream.of(Arguments.of("Convert an Integer (42) to long", Integer.valueOf(42), 42L), Arguments.of("Convert a Long value to long; identity conversion", Long.valueOf(1_234_567_890_123L), 1_234_567_890_123L), Arguments.of("Convert a Double (3.14) to long; fractional part is truncated", Double.valueOf(3.14), 3L), Arguments.of("Convert a BigInteger to long; value fits within long range", new BigInteger("9876543210"), 9_876_543_210L), Arguments.of("Convert a BigDecimal to long; fractional part is truncated", new BigDecimal("12345.678"), 12_345L), Arguments.of("Convert a Short to long", Short.valueOf((short) 7), 7L), Arguments.of("Convert a Byte (negative) to long", Byte.valueOf((byte) -4), -4L));
    }

    private static Stream<Arguments> provideEdgeCases() {
        return Stream.of(Arguments.of("Convert Long.MAX_VALUE; should return the same maximum long value", Long.MAX_VALUE, Long.MAX_VALUE), Arguments.of("Convert Long.MIN_VALUE; should return the same minimum long value", Long.MIN_VALUE, Long.MIN_VALUE), Arguments.of("Convert Float.NaN; casting NaN to long yields 0", Float.NaN, 0L), Arguments.of("Convert Double.POSITIVE_INFINITY; overflow maps to Long.MAX_VALUE", Double.POSITIVE_INFINITY, Long.MAX_VALUE), Arguments.of("Convert Double.NEGATIVE_INFINITY; underflow maps to Long.MIN_VALUE", Double.NEGATIVE_INFINITY, Long.MIN_VALUE));
    }

    private static Stream<Arguments> provideOverflowBehavior() {
        return Stream.of(// 9223372036854775808 = Long.MAX_VALUE + 1 → wraps to Long.MIN_VALUE
        Arguments.of("Convert a BigInteger one greater than Long.MAX_VALUE; wraps to Long.MIN_VALUE", new BigInteger("9223372036854775808"), Long.MIN_VALUE), // -9223372036854775809 = Long.MIN_VALUE - 1 → wraps to Long.MAX_VALUE
        Arguments.of("Convert a BigInteger one less than Long.MIN_VALUE; wraps to Long.MAX_VALUE", new BigInteger("-9223372036854775809"), Long.MAX_VALUE));
    }

    private static Stream<Arguments> provideInvalidInput() {
        return Stream.of(Arguments.of("Passing a String should cause a ClassCastException because it is not a Number", "123"), Arguments.of("Passing a Date (not a Number) should also result in a ClassCastException", new java.util.Date()));
    }

    private static Stream<Arguments> provideAtomicTypes() {
        return Stream.of(Arguments.of("AtomicInteger implements Number; its longValue() should return the stored int as a long", new AtomicInteger(5), 5L));
    }

    @Test
    void toLong_WithInteger_ReturnsLongValue() {
        Integer source = 42;
        long result = NumberConversions.toLong(source, dummyConverter);
        assertEquals(42L, result, "Integer should be converted to its long value");
    }

    @Test
    void toLong_WithLong_ReturnsSameLong() {
        Long source = 9_223_372_036_854_775_807L;
        long result = NumberConversions.toLong(source, dummyConverter);
        assertEquals(Long.MAX_VALUE, result, "Long should be returned unchanged");
    }

    @Test
    void toLong_WithDouble_TruncatesFraction() {
        Double source = 123.987;
        long result = NumberConversions.toLong(source, dummyConverter);
        assertEquals(123L, result, "Double should be truncated to its long part");
    }

    @Test
    void toLong_DoesNotInteractWithConverter() {
        Number source = Integer.valueOf(7);
        NumberConversions.toLong(source, mockConverter);
        verifyNoInteractions(mockConverter);
    }

    @Test
    void toLong_WithAtomicLong_ThrowsClassCastException() {
        AtomicLong source = new AtomicLong(5L);
        assertThrows(ClassCastException.class, () -> NumberConversions.toLong(source, dummyConverter), "Passing a non‑Number should result in ClassCastException");
    }

    /* --------------------------------------------------------------
     *  Successful conversion cases – all should return the expected long.
     * -------------------------------------------------------------- */
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("provideSuccessfulConversions")
    void toLong_successfulConversions(String description, Object from, long expected) {
        long result = NumberConversions.toLong(from, dummyConverter);
        assertEquals(expected, result, description);
    }

    /* --------------------------------------------------------------
     *  Edge cases – extreme numeric values.
     * -------------------------------------------------------------- */
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("provideEdgeCases")
    void toLong_edgeCases(String description, Object from, long expected) {
        long result = NumberConversions.toLong(from, dummyConverter);
        assertEquals(expected, result, description);
    }

    /* --------------------------------------------------------------
     *  Overflow / wrap‑around behaviour of {@link BigInteger#longValue()}.
     * -------------------------------------------------------------- */
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("provideOverflowBehavior")
    void toLong_overflowBehavior(String description, Object from, long expected) {
        long result = NumberConversions.toLong(from, dummyConverter);
        assertEquals(expected, result, description);
    }

    /* --------------------------------------------------------------
     *  Invalid input – non‑Number objects should cause ClassCastException.
     * -------------------------------------------------------------- */
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("provideInvalidInput")
    void toLong_invalidInput(String description, Object from) {
        assertThrows(ClassCastException.class, () -> NumberConversions.toLong(from, dummyConverter), description);
    }

    /* --------------------------------------------------------------
     *  Null input – should throw NullPointerException when casting.
     * -------------------------------------------------------------- */
    @Test
    void toLong_nullInput() {
        assertThrows(NullPointerException.class, () -> NumberConversions.toLong(null, dummyConverter), "A null 'from' argument should trigger a NullPointerException when cast to Number.");
    }

    /* --------------------------------------------------------------
     *  Converter argument is ignored – verify with a custom Converter that would fail if used.
     * -------------------------------------------------------------- */
    @Test
    void toLong_converterIgnored() {
        // Create a mock Converter that throws on any method call.
        Converter evilConverter = mock(Converter.class, invocation -> {
            throw new RuntimeException("Converter should not be used");
        });
        Integer source = 42;
        long result = NumberConversions.toLong(source, evilConverter);
        assertEquals(42L, result, "Even when a non‑null Converter is supplied, toLong ignores it and correctly converts the Integer.");
    }

    /* --------------------------------------------------------------
     *  Atomic number types – AtomicInteger implements Number, AtomicLong does not.
     * -------------------------------------------------------------- */
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("provideAtomicTypes")
    void toLong_atomicTypes(String description, Object from, long expected) {
        long result = NumberConversions.toLong(from, dummyConverter);
        assertEquals(expected, result, description);
    }

    @Test
    void toLong_atomicLong_throwsClassCastException() {
        AtomicLong source = new AtomicLong(1234567890123L);
        assertThrows(ClassCastException.class, () -> NumberConversions.toLong(source, dummyConverter), "AtomicLong does NOT implement Number and should cause ClassCastException.");
    }

    /* --------------------------------------------------------------
     *  Custom Number subclass – verifies that toLong uses Number.longValue().
     * -------------------------------------------------------------- */
    @Test
    void toLong_customNumberSubclass() {
        Number custom = new Number() {

            @Override
            public int intValue() {
                return 0;
            }

            @Override
            public long longValue() {
                return 555L;
            }

            @Override
            public float floatValue() {
                return 0f;
            }

            @Override
            public double doubleValue() {
                return 0d;
            }
        };
        long result = NumberConversions.toLong(custom, dummyConverter);
        assertEquals(555L, result, "Custom Number subclass should return its overridden longValue().");
    }

    /* --------------------------------------------------------------
     *  Number subclass that throws from longValue() – exception must propagate.
     * -------------------------------------------------------------- */
    @Test
    void toLong_numberSubclassException() {
        Number bad = new Number() {

            @Override
            public int intValue() {
                return 0;
            }

            @Override
            public long longValue() {
                throw new IllegalStateException("longValue failure");
            }

            @Override
            public float floatValue() {
                return 0f;
            }

            @Override
            public double doubleValue() {
                return 0d;
            }
        };
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> NumberConversions.toLong(bad, dummyConverter), "Exception from Number.longValue() should propagate unchanged.");
        assertEquals("longValue failure", ex.getMessage());
    }
}
