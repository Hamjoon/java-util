package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import java.util.concurrent.atomic.AtomicLong;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.time.LocalDate;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class CharacterConversions_toAtomicLong_Test {

    /**
     * Converter instance required by the method signature (not used internally).
     */
    private Converter converter;

    @BeforeEach
    void setupBeforeEach() {
        // Create a real Converter – the method under test does not depend on its behaviour.
        // ConverterOptions is abstract, so we instantiate an anonymous subclass.
        converter = new Converter(new ConverterOptions() {
        });
    }

    @AfterEach
    void teardownAfterEach() {
        // Nothing to clean up per‑test.
        converter = null;
    }

    private static Stream<Arguments> successfulConversionProvider() {
        return Stream.of(// Valid conversions to AtomicLong
        Arguments.of(Character.valueOf('A'), null, 65L), Arguments.of(Integer.valueOf(97), null, 97L), Arguments.of(Byte.valueOf((byte) 50), null, 50L), Arguments.of(Short.valueOf((short) 1200), null, 1200L), Arguments.of(Long.valueOf(123456L), null, 123456L), // Boundary and overflow handling
        Arguments.of(Integer.valueOf(0), null, 0L), Arguments.of(Integer.valueOf(65535), null, 65535L), // wraps around
        // -1 -> 0xFFFF
        Arguments.of(Integer.valueOf(65536), null, 0L), Arguments.of(Integer.valueOf(-1), null, 65535L), Arguments.of(Character.valueOf('\u0000'), null, 0L), Arguments.of(Character.valueOf('\uFFFF'), null, 65535L), // Large numeric types and sign extension
        Arguments.of(Short.valueOf((short) -2000), null, 63536L), Arguments.of(Byte.valueOf((byte) -128), null, 65408L), Arguments.of(Long.valueOf(70000L), null, 4464L), // Converter parameter ignored (non‑null Converter)
        Arguments.of(Integer.valueOf(100), new Converter(new ConverterOptions() {
        }), 100L));
    }

    private static Stream<Arguments> exceptionalConversionProvider() {
        return Stream.of(// Null handling
        Arguments.of(null, NullPointerException.class), // Invalid type handling
        Arguments.of(Boolean.TRUE, ClassCastException.class), Arguments.of("Z", ClassCastException.class), Arguments.of(new BigInteger("123"), ClassCastException.class), // Additional ClassCastException scenarios
        Arguments.of(Float.valueOf(12.34f), ClassCastException.class), Arguments.of(Double.valueOf(56.78), ClassCastException.class), Arguments.of(new BigDecimal("12345"), ClassCastException.class), Arguments.of(new char[] { 'a', 'b' }, ClassCastException.class), Arguments.of(new Object(), ClassCastException.class), Arguments.of(LocalDate.now(), ClassCastException.class), Arguments.of(new AtomicInteger(5), ClassCastException.class));
    }

    @Test
    void toAtomicLong_WithCharacter_returnsCorrectAtomicLong() {
        // given
        // Unicode value 65
        Character input = 'A';
        // when
        AtomicLong result = CharacterConversions.toAtomicLong(input, converter);
        // then
        assertNotNull(result, "Resulting AtomicLong should not be null");
        assertEquals(65L, result.get(), "AtomicLong should contain the char's numeric value");
    }

    @Test
    void toAtomicLong_WithCharPrimitive_returnsCorrectAtomicLong() {
        // given
        // Unicode value 122
        char input = 'z';
        // when
        AtomicLong result = CharacterConversions.toAtomicLong(input, converter);
        // then
        assertNotNull(result);
        assertEquals(122L, result.get());
    }

    @Test
    void toAtomicLong_WithInvalidType_throwsClassCastException() {
        // given
        Integer invalidInput = 123;
        // when / then
        assertThrows(ClassCastException.class, () -> CharacterConversions.toAtomicLong(invalidInput, converter), "Casting a non‑character object should throw ClassCastException");
    }

    @Test
    void toAtomicLong_WithNull_throwsNullPointerException() {
        // given
        Object nullInput = null;
        // when / then
        assertThrows(NullPointerException.class, () -> CharacterConversions.toAtomicLong(nullInput, converter), "Passing null should result in NullPointerException due to unboxing");
    }

    @ParameterizedTest(name = "[{index}] from={0}, converter={1} → {2}")
    @MethodSource("successfulConversionProvider")
    void toAtomicLong_SuccessfulConversions(Object from, Converter conv, long expected) {
        // when
        AtomicLong result = CharacterConversions.toAtomicLong(from, conv);
        // then
        assertNotNull(result, "Result should never be null for successful conversion");
        assertEquals(expected, result.get(), () -> "Expected AtomicLong value " + expected + " but got " + result.get());
    }

    @ParameterizedTest(name = "[{index}] from={0} → throws {1}")
    @MethodSource("exceptionalConversionProvider")
    void toAtomicLong_ExceptionalConversions(Object from, Class<? extends Throwable> expectedException) {
        // when / then
        assertThrows(expectedException, () -> CharacterConversions.toAtomicLong(from, null), () -> "Expected " + expectedException.getSimpleName() + " for input: " + from);
    }
}
