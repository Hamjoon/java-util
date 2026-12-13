package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.math.BigDecimal;
import java.util.Date;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Stream;
import org.mockito.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
// <-- added for any(), eq(), when(), thenReturn(), thenThrow()
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class NumberConversions_isFloatTypeNotZero_Test {

    private Converter converter;

    /**
     * A mock converter that always returns {@code 0.0d} for any conversion request.
     */
    @Mock
    private Converter zeroReturningConverter;

    /**
     * A mock converter that always throws {@link IllegalArgumentException}.
     */
    @Mock
    private Converter illegalArgumentThrowingConverter;

    /**
     * A mock converter that always throws {@link NullPointerException}.
     */
    @Mock
    private Converter nullPointerThrowingConverter;

    /**
     * The default converter used for most tests.
     */
    private Converter defaultConverter;

    /**
     * Simple concrete implementation of {@link Converter} used in the tests.
     * Extends {@link Converter} (it is a concrete class, not an interface).
     */
//     private static class SimpleConverter extends Converter {

        SimpleConverter() {
            super(new ConverterOptions() {
            });
        }

        @SuppressWarnings("unchecked")
        @Override
        public <T> T convert(Object source, Class<T> target) {
            if (target == Double.class) {
                if (source == null) {
                    throw new NullPointerException("source is null");
                }
                if (source instanceof Number) {
                    return (T) Double.valueOf(((Number) source).doubleValue());
                }
                if (source instanceof String) {
                    // Double.valueOf throws NumberFormatException for non‑numeric strings
                    return (T) Double.valueOf((String) source);
                }
                // Anything else is not convertible to a double
                throw new ClassCastException("Cannot convert " + source.getClass() + " to Double");
            }
            throw new IllegalArgumentException("Unsupported target type: " + target);
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Default converter with standard options.
        // ConverterOptions is abstract, so we create an anonymous subclass.
        converter = new Converter(new ConverterOptions() {
        });
        // Configure the mock converters
        // zeroReturningConverter → always returns 0.0
        when(zeroReturningConverter.convert(any(), eq(Double.class))).thenReturn(0.0d);
        // illegalArgumentThrowingConverter → throws IllegalArgumentException
        when(illegalArgumentThrowingConverter.convert(any(), eq(Double.class))).thenThrow(new IllegalArgumentException("forced IllegalArgumentException"));
        // nullPointerThrowingConverter → throws NullPointerException
        when(nullPointerThrowingConverter.convert(any(), eq(Double.class))).thenThrow(new NullPointerException("forced NullPointerException"));
        // Simple concrete converters used for the “bridge” tests
        defaultConverter = new SimpleConverter();
        zeroReturningConverter = new SimpleConverter() {

            @SuppressWarnings("unchecked")
            @Override
            public <T> T convert(Object source, Class<T> target) {
                if (target == Double.class) {
                    return (T) Double.valueOf(0.0d);
                }
                throw new IllegalArgumentException("Unsupported target type");
            }
        };
        illegalArgumentThrowingConverter = new SimpleConverter() {

            @SuppressWarnings("unchecked")
            @Override
            public <T> T convert(Object source, Class<T> target) {
                throw new IllegalArgumentException("forced IllegalArgumentException");
            }
        };
        nullPointerThrowingConverter = new SimpleConverter() {

            @SuppressWarnings("unchecked")
            @Override
            public <T> T convert(Object source, Class<T> target) {
                throw new NullPointerException("forced NullPointerException");
            }
        };
    }

    @AfterEach
    void teardownAfterEach() {
        converter = null;
        zeroReturningConverter = null;
        illegalArgumentThrowingConverter = null;
        nullPointerThrowingConverter = null;
    }

    private static Stream<Arguments> booleanResultProvider() {
        return Stream.of(// Non‑zero floating values
        Arguments.of("Double 5.5 → true", 5.5, null, true), Arguments.of("String \"3.14\" with default converter → true", "3.14", null, true), Arguments.of("BigDecimal \"2.718\" → true", new BigDecimal("2.718"), null, true), // Zero floating values
        Arguments.of("Double 0.0 → false", 0.0, null, false), Arguments.of("String \"0\" → false", "0", null, false), Arguments.of("BigDecimal \"0\" → false", new BigDecimal("0"), null, false), // Negative floating values
        Arguments.of("Double -3.5 → true", -3.5, null, true), Arguments.of("String \"-2.0\" → true", "-2.0", null, true), // Special floating values
        Arguments.of("Double.NaN → true", Double.NaN, null, true), Arguments.of("Double.POSITIVE_INFINITY → true", Double.POSITIVE_INFINITY, null, true), Arguments.of("Double.NEGATIVE_INFINITY → true", Double.NEGATIVE_INFINITY, null, true), // Null input handling
        Arguments.of("null source → false", null, null, false), // Custom converter forcing zero
        Arguments.of("String \"123\" with ZeroReturningConverter → false", "123", "ZERO", false), // Atomic numeric types
        Arguments.of("AtomicInteger(7) → true", new AtomicInteger(7), null, true), Arguments.of("AtomicLong(0L) → false", new AtomicLong(0L), null, false), // Float wrapper instances
        Arguments.of("Float(4.2f) → true", new Float(4.2f), null, true), Arguments.of("Float(0f) → false", new Float(0f), null, false), // Unsupported / non‑numeric types (treated as zero by default conversion)
        Arguments.of("new Object() → false", new Object(), null, false));
    }

    private static Stream<Arguments> exceptionResultProvider() {
        return Stream.of(// Non‑numeric String parsing error
        Arguments.of("String \"abc\" → NumberFormatException", "abc", null, NumberFormatException.class), // Converter throws IllegalArgumentException
        Arguments.of("String \"123\" with IllegalArgumentExceptionThrowingConverter → IllegalArgumentException", "123", "ILLEGAL_ARG", IllegalArgumentException.class), // Converter throws NullPointerException
        Arguments.of("Integer 42 with NullPointerExceptionThrowingConverter → NullPointerException", 42, "NULL_PTR", NullPointerException.class), // Unsupported type causing ClassCastException
        Arguments.of("java.util.Date → ClassCastException", new Date(), null, ClassCastException.class), // Boolean source value not convertible
        Arguments.of("Boolean.TRUE → IllegalArgumentException", Boolean.TRUE, null, IllegalArgumentException.class));
    }

    /**
     * Returns the appropriate {@link Converter} instance for a given name.
     *
     * @param name {@code null} or {@code "DEFAULT"} → the default {@code converter}
     * @param name {@code "ZERO"} → {@code zeroReturningConverter}
     * @param name {@code "ILLEGAL_ARG"} → {@code illegalArgumentThrowingConverter}
     * @param name {@code "NULL_PTR"} → {@code nullPointerThrowingConverter}
     * @return the requested {@link Converter}
     */
    private Converter resolveConverter(Object name) {
        if (name == null) {
            return defaultConverter;
        }
        switch(name.toString()) {
            case "ZERO":
                return zeroReturningConverter;
            case "ILLEGAL_ARG":
                return illegalArgumentThrowingConverter;
            case "NULL_PTR":
                return nullPointerThrowingConverter;
            default:
                return defaultConverter;
        }
    }

    @Test
    void returnsFalseWhenDoubleZero() {
        assertFalse(NumberConversions.isFloatTypeNotZero(0.0d, defaultConverter));
    }

    @Test
    void returnsTrueWhenDoubleNonZero() {
        assertTrue(NumberConversions.isFloatTypeNotZero(12.34d, defaultConverter));
    }

    @Test
    void returnsFalseWhenFloatZero() {
        assertFalse(NumberConversions.isFloatTypeNotZero(0.0f, defaultConverter));
    }

    @Test
    void returnsTrueWhenFloatNonZero() {
        assertTrue(NumberConversions.isFloatTypeNotZero(-7.89f, defaultConverter));
    }

    @Test
    void returnsFalseWhenIntegerZero() {
        assertFalse(NumberConversions.isFloatTypeNotZero(0, defaultConverter));
    }

    @Test
    void returnsTrueWhenIntegerNonZero() {
        assertTrue(NumberConversions.isFloatTypeNotZero(42, defaultConverter));
    }

    @Test
    void returnsFalseWhenStringZero() {
        assertFalse(NumberConversions.isFloatTypeNotZero("0", defaultConverter));
    }

    @Test
    void returnsTrueWhenStringNonZero() {
        assertTrue(NumberConversions.isFloatTypeNotZero("3.1415", defaultConverter));
    }

    @Test
    void returnsFalseWhenNull() {
        assertFalse(NumberConversions.isFloatTypeNotZero(null, defaultConverter));
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("booleanResultProvider")
    void testBooleanResults(String description, Object from, Converter usedConverter, boolean expected) {
        Converter conv = (usedConverter == null) ? defaultConverter : usedConverter;
        assertEquals(expected, NumberConversions.isFloatTypeNotZero(from, conv), description);
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("exceptionResultProvider")
    void testExceptionPropagation(String description, Object from, Converter usedConverter, Class<? extends Throwable> expectedException) {
        Converter conv = (usedConverter == null) ? defaultConverter : usedConverter;
        assertThrows(expectedException, () -> NumberConversions.isFloatTypeNotZero(from, conv), description);
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("booleanResultProvider")
    void bridgeBooleanResults(String description, Object from, Object converterName, boolean expected) {
        Converter used = resolveConverter(converterName);
        testBooleanResults(description, from, used, expected);
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("exceptionResultProvider")
    void bridgeExceptionResults(String description, Object from, Object converterName, Class<? extends Throwable> expectedException) {
        Converter used = resolveConverter(converterName);
        testExceptionPropagation(description, from, used, expectedException);
    }
}