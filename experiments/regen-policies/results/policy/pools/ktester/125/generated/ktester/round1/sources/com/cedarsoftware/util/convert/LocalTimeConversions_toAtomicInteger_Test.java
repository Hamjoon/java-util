package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.time.LocalTime;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class LocalTimeConversions_toAtomicInteger_Test {

    // the Converter used by the static conversion methods
    private Converter converter;

    @BeforeEach
    void setupBeforeEach() {
        // Use the default constructor – it creates a Converter with default options.
//         converter = new Converter();
    }

    @AfterEach
    void teardownAfterEach() {
        // Release the reference – helps the GC and makes sure each test gets a fresh instance.
        converter = null;
    }

    /**
     * Supplies the valid conversion test data.
     *
     * <p>Each entry contains:
     * <ul>
     *   <li>a human‑readable description (used as the test name),</li>
     *   <li>the source object to convert,</li>
     *   <li>the expected {@code int} value inside the resulting {@code AtomicInteger}.</li>
     * </ul>
     */
    private static Stream<Arguments> validNumericProvider() {
        return Stream.of(// Integer fits in int range
        Arguments.of("Converts an Integer object directly to an AtomicInteger; value fits in int range.", 42, 42), // Long within int range
        Arguments.of("Converts a Long that is within the int range; the long is cast to int without loss.", 123456789L, 123456789), // Long larger than Integer.MAX_VALUE – expect truncation of high‑order bits
        // Expected value is the result of casting the long to int.
        Arguments.of("Converts a Long larger than Integer.MAX_VALUE; casting truncates the high-order bits.", 5000000000L, (int) 5000000000L), // BigInteger equal to Integer.MAX_VALUE
        Arguments.of("Converts a BigInteger that equals Integer.MAX_VALUE; should map exactly.", new BigInteger("2147483647"), 2147483647), // BigDecimal with fractional part – fractional part discarded
        Arguments.of("Converts a BigDecimal with a fractional part; the fractional part is discarded.", new BigDecimal("123.987"), 123), // Numeric String
        Arguments.of("Converts a numeric String to an AtomicInteger.", "256", 256));
    }

    /**
     * Supplies the exception test data.
     *
     * <p>Each entry contains:
     * <ul>
     *   <li>a description,</li>
     *   <li>the source object,</li>
     *   <li>the Converter instance (may be {@code null}),</li>
     *   <li>the expected exception class.</li>
     * </ul>
     */
    private static Stream<Arguments> exceptionProvider() {
        // A real Converter instance will be created in the test method via the @BeforeEach setup.
        // For the null‑converter case we pass {@code null} directly.
//         return Stream.of(Arguments.of("Passing a null 'from' argument should cause a NullPointerException.", null, new Converter(), NullPointerException.class), Arguments.of("Providing a null Converter should result in a NullPointerException.", "123", null, NullPointerException.class), Arguments.of("A non‑numeric String cannot be parsed to a number; should throw NumberFormatException.", "notANumber", new Converter(), NumberFormatException.class), Arguments.of("A Boolean value is not convertible to a numeric type; should raise ClassCastException.", true, new Converter(), ClassCastException.class), Arguments.of("An arbitrary Object with no numeric representation should cause IllegalArgumentException.", new Object(), new Converter(), IllegalArgumentException.class), Arguments.of("LocalTime cannot be interpreted as a numeric value; conversion should fail with IllegalArgumentException.", LocalTime.now(), new Converter(), IllegalArgumentException.class));
    }

    @Test
    void toAtomicInteger_fromInteger_returnsSameValue() {
        Integer source = 42;
        AtomicInteger result = LocalTimeConversions.toAtomicInteger(source, converter);
        assertNotNull(result, "Result must not be null");
        assertEquals(42, result.get(), "AtomicInteger should contain the integer value of the source");
    }

    @Test
    void toAtomicInteger_fromLong_returnsTruncatedValue() {
        // fits in int range
        Long source = 123L;
        AtomicInteger result = LocalTimeConversions.toAtomicInteger(source, converter);
        assertEquals(123, result.get());
    }

    @Test
    void toAtomicInteger_fromStringNumeric_returnsParsedValue() {
        String source = "256";
        AtomicInteger result = LocalTimeConversions.toAtomicInteger(source, converter);
        assertEquals(256, result.get());
    }

    @Test
    void toAtomicInteger_fromStringNonNumeric_throwsNumberFormatException() {
        String source = "not-a-number";
        // The underlying conversion to long will throw NumberFormatException for an invalid number.
        assertThrows(NumberFormatException.class, () -> LocalTimeConversions.toAtomicInteger(source, converter));
    }

    @Test
    void toAtomicInteger_fromNull_returnsZero() {
        Object source = null;
        AtomicInteger result = LocalTimeConversions.toAtomicInteger(source, converter);
        assertEquals(0, result.get(), "Null source should be converted to 0");
    }

    @Test
    void toAtomicInteger_fromBigDecimal_returnsIntValue() {
        java.math.BigDecimal source = new java.math.BigDecimal("789");
        AtomicInteger result = LocalTimeConversions.toAtomicInteger(source, converter);
        assertEquals(789, result.get());
    }

    @Test
    void toAtomicInteger_fromAtomicLong_returnsIntValue() {
        java.util.concurrent.atomic.AtomicLong source = new java.util.concurrent.atomic.AtomicLong(555L);
        AtomicInteger result = LocalTimeConversions.toAtomicInteger(source, converter);
        assertEquals(555, result.get());
    }

    /**
     * Parameterised test covering all valid numeric conversion scenarios described in the JSON spec.
     */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("validNumericProvider")
    void toAtomicInteger_validNumericConversions(String description, Object from, int expected) {
        AtomicInteger result = LocalTimeConversions.toAtomicInteger(from, converter);
        assertNotNull(result, "Result must not be null");
        assertEquals(expected, result.get(), () -> "AtomicInteger value mismatch for source [" + from + "]");
    }

    /**
     * Parameterised test that verifies the method throws the expected exception for invalid inputs.
     */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("exceptionProvider")
    void toAtomicInteger_exceptionScenarios(String description, Object from, Converter conv, Class<? extends Throwable> expectedException) {
        // The lambda captures the call that is expected to throw.
        assertThrows(expectedException, () -> LocalTimeConversions.toAtomicInteger(from, conv), () -> "Expected " + expectedException.getSimpleName() + " for case: " + description);
    }
}