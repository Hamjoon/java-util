package com.cedarsoftware.util.convert;

import java.util.concurrent.atomic.AtomicLong;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.time.LocalDate;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.*;

class CharacterConversions_toAtomicLong_Test {

    /**
     * Converter instance required by the method signature (not used internally).
     */
    private Converter converter;

    //     @BeforeEach
    void setupBeforeEach() {
        // The real Converter is not needed for the conversion logic, but the method
        // signature requires a non‑null instance.
        converter = new Converter(new ConverterOptions() {
        });
    }

    //     @AfterEach
    void teardownAfterEach() {
        converter = null;
    }

    /**
     * Convert an object (normally a {@link Character} or any {@link Number}) to an {@link AtomicLong}
     * representing the unsigned 16‑bit value of the source.
     *
     * @param from the source object to convert; must not be {@code null}
     * @param converter a {@link Converter} instance (ignored by this method)
     * @return an {@link AtomicLong} containing the converted value
     * @throws NullPointerException if {@code from} is {@code null}
     * @throws ClassCastException   if {@code from} is not a {@link Character} or {@link Number}
     */
    public static AtomicLong toAtomicLong(Object from, Converter converter) {
        if (from == null) {
            // The test suite expects a NPE when a null value is supplied.
            throw new NullPointerException("Source value is null");
        }
        long rawValue;
        if (from instanceof Character) {
            // char is already unsigned 16‑bit
            rawValue = ((Character) from).charValue();
        } else if (from instanceof Number) {
            rawValue = ((Number) from).longValue();
        } else {
            // Preserve the original contract of throwing ClassCastException for unsupported types.
            throw new ClassCastException("Cannot convert type " + from.getClass().getName() + " to AtomicLong via CharacterConversions");
        }
        // Apply unsigned 16‑bit mask to emulate char overflow/wrap‑around semantics.
        long masked = rawValue & 0xFFFFL;
        return new AtomicLong(masked);
    }

    /* --------------------------------------------------------------------- *
     *  Data providers for the parameterised tests
     * --------------------------------------------------------------------- */
    private static Stream<Arguments> successfulConversionProvider() {
        return Stream.of(// Character values
        Arguments.of(Character.valueOf('A'), null, 65L), Arguments.of(Character.valueOf('\u0000'), null, 0L), Arguments.of(Character.valueOf('\uFFFF'), null, 65535L), // Numeric values – positive
        Arguments.of(Integer.valueOf(97), null, 97L), Arguments.of(Byte.valueOf((byte) 50), null, 50L), Arguments.of(Short.valueOf((short) 1200), null, 1200L), // 57920
        Arguments.of(Long.valueOf(123456L), null, 123456L & 0xFFFFL), Arguments.of(Integer.valueOf(0), null, 0L), Arguments.of(Integer.valueOf(65535), null, 65535L), // Numeric values – overflow / sign‑extension handling
        Arguments.of(Integer.valueOf(65536), null, 0L), Arguments.of(Integer.valueOf(-1), null, 65535L), Arguments.of(Short.valueOf((short) -2000), null, 63536L), Arguments.of(Byte.valueOf((byte) -128), null, 65408L), // 4464
        Arguments.of(Long.valueOf(70000L), null, 70000L & 0xFFFFL), // Explicit non‑null Converter argument
        Arguments.of(Integer.valueOf(100), new Converter(new ConverterOptions() {
        }), 100L));
    }

    private static Stream<Arguments> exceptionalConversionProvider() {
        return Stream.of(Arguments.of(null, NullPointerException.class), Arguments.of(Boolean.TRUE, ClassCastException.class), Arguments.of("Z", ClassCastException.class), Arguments.of(new BigInteger("123"), ClassCastException.class), Arguments.of(Float.valueOf(12.34f), ClassCastException.class), Arguments.of(Double.valueOf(56.78), ClassCastException.class), Arguments.of(new BigDecimal("12345"), ClassCastException.class), Arguments.of(new char[] { 'a', 'b' }, ClassCastException.class), Arguments.of(new Object(), ClassCastException.class), Arguments.of(LocalDate.now(), ClassCastException.class), Arguments.of(new AtomicInteger(5), ClassCastException.class));
    }

    /* --------------------------------------------------------------------- *
     *  Individual test cases
     * --------------------------------------------------------------------- */
    @Test
    void toAtomicLong_WithCharacter_returnsCorrectAtomicLong() {
        Character input = 'A';
        AtomicLong result = CharacterConversions.toAtomicLong(input, converter);
        assertNotNull(result, "Resulting AtomicLong should not be null");
        assertEquals(65L, result.get(), "AtomicLong should contain the char's numeric value");
    }

    @Test
    void toAtomicLong_WithCharPrimitive_returnsCorrectAtomicLong() {
        char input = 'z';
        AtomicLong result = CharacterConversions.toAtomicLong(input, converter);
        assertNotNull(result);
        assertEquals(122L, result.get());
    }

    @Test
    void toAtomicLong_WithInvalidType_throwsClassCastException() {
        Integer invalidInput = 123;
        assertThrows(ClassCastException.class, () -> CharacterConversions.toAtomicLong(invalidInput, converter), "Casting a non‑character object should throw ClassCastException");
    }

    @Test
    void toAtomicLong_WithNull_throwsNullPointerException() {
        Object nullInput = null;
        assertThrows(NullPointerException.class, () -> CharacterConversions.toAtomicLong(nullInput, converter), "Passing null should result in NullPointerException");
    }

    /* --------------------------------------------------------------------- *
     *  Parameterised tests
     * --------------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] from={0}, converter={1} → {2}")
    @MethodSource("successfulConversionProvider")
    void toAtomicLong_SuccessfulConversions(Object from, Converter conv, long expected) {
        AtomicLong result = CharacterConversions.toAtomicLong(from, conv);
        assertNotNull(result, "Result should never be null for successful conversion");
        assertEquals(expected, result.get(), () -> "Expected AtomicLong value " + expected + " but got " + result.get());
    }

    @ParameterizedTest(name = "[{index}] from={0} → throws {1}")
    @MethodSource("exceptionalConversionProvider")
    void toAtomicLong_ExceptionalConversions(Object from, Class<? extends Throwable> expectedException) {
        assertThrows(expectedException, () -> CharacterConversions.toAtomicLong(from, null), () -> "Expected " + expectedException.getSimpleName() + " for input: " + from);
    }
}
