package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.time.LocalTime;
import java.math.BigInteger;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.util.stream.Stream;
import static org.junit.jupiter.params.provider.Arguments.arguments;

@ExtendWith(MockitoExtension.class)
class LocalTimeConversions_toBigInteger_Test {

    // not used by the method but required by the signature
    private Converter converter;

    @BeforeEach
    void setupBeforeEach() {
        // Default mock – individual tests may replace it with null when required
        converter = mock(Converter.class);
    }

    private static Stream<Arguments> validConversionsProvider() {
        return Stream.of(arguments("Midnight (00:00:00) → 0 nanoseconds", LocalTime.of(0, 0, 0), null, "0"), arguments("Typical time 12:34:56.789123456 → total nanoseconds", LocalTime.of(12, 34, 56, 789_123_456), null, // pre‑computed: 12h*3_600_000_000_000 + 34m*60_000_000_000 + 56s*1_000_000_000 + 789_123_456
        String.valueOf(LocalTime.of(12, 34, 56, 789_123_456).toNanoOfDay())), arguments("Maximum time (23:59:59.999999999) → max nanoseconds of a day", LocalTime.MAX, null, String.valueOf(LocalTime.MAX.toNanoOfDay())), arguments("Minimum time (same as midnight) → 0 nanoseconds", LocalTime.MIN, null, "0"));
    }

    private static Stream<Arguments> edgeNanosecondsProvider() {
        return Stream.of(arguments("One nanosecond after midnight → 1", LocalTime.of(0, 0, 0, 1), null, "1"), arguments("23:59:59.000000000 → nanoseconds just before the final nanosecond", LocalTime.of(23, 59, 59, 0), null, String.valueOf(LocalTime.of(23, 59, 59, 0).toNanoOfDay())), // Use a mock Converter instance – the method ignores the converter argument.
        arguments("Midnight with a non‑null Converter instance → 0", LocalTime.of(0, 0, 0, 0), mock(Converter.class), "0"));
    }

    private static Stream<Arguments> exceptionScenariosProvider() {
        return Stream.of(arguments("Null source should raise NullPointerException", null, null, NullPointerException.class), arguments("Wrong type (Integer) should raise ClassCastException", Integer.valueOf(123), null, ClassCastException.class));
    }

    @Test
    void testToBigIntegerMidnight() {
        // 00:00:00.000000000
        LocalTime lt = LocalTime.MIDNIGHT;
        BigInteger result = LocalTimeConversions.toBigInteger(lt, converter);
        assertEquals(BigInteger.ZERO, result);
    }

    @Test
    void testToBigIntegerTypicalTime() {
        // 12:34:56.123456789
        LocalTime lt = LocalTime.of(12, 34, 56, 123_456_789);
        BigInteger expected = BigInteger.valueOf(lt.toNanoOfDay());
        BigInteger result = LocalTimeConversions.toBigInteger(lt, converter);
        assertEquals(expected, result);
    }

    @Test
    void testToBigIntegerMaximumTime() {
        // 23:59:59.999999999
        LocalTime lt = LocalTime.MAX;
        BigInteger expected = BigInteger.valueOf(lt.toNanoOfDay());
        BigInteger result = LocalTimeConversions.toBigInteger(lt, converter);
        assertEquals(expected, result);
    }

    @Test
    void testToBigIntegerNullThrowsNPE() {
        assertThrows(NullPointerException.class, () -> LocalTimeConversions.toBigInteger(null, converter));
    }

    @Test
    void testToBigIntegerWrongTypeThrowsClassCastException() {
        assertThrows(ClassCastException.class, () -> LocalTimeConversions.toBigInteger("not a LocalTime", converter));
    }

    /* --------------------------------------------------------------
     *  Valid LocalTime conversions
     * -------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("validConversionsProvider")
    void testValidConversions(String description, LocalTime from, Converter suppliedConverter, String expectedDecimalString) {
        // Use the supplied converter (may be null) – the method ignores it.
        BigInteger result = LocalTimeConversions.toBigInteger(from, suppliedConverter);
        BigInteger expected = new BigInteger(expectedDecimalString);
        assertEquals(expected, result, description);
    }

    /* --------------------------------------------------------------
     *  Edge nanosecond values
     * -------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("edgeNanosecondsProvider")
    void testEdgeNanosecondValues(String description, LocalTime from, Converter suppliedConverter, String expectedDecimalString) {
        BigInteger result = LocalTimeConversions.toBigInteger(from, suppliedConverter);
        BigInteger expected = new BigInteger(expectedDecimalString);
        assertEquals(expected, result, description);
    }

    /* --------------------------------------------------------------
     *  Exception scenarios
     * -------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("exceptionScenariosProvider")
    void testExceptionScenarios(String description, Object from, Converter suppliedConverter, Class<? extends Throwable> expectedException) {
        assertThrows(expectedException, () -> LocalTimeConversions.toBigInteger(from, suppliedConverter), description);
    }
}
