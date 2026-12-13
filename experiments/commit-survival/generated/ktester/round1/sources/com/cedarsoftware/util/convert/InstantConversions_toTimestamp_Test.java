package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.sql.Timestamp;
import java.time.Instant;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.time.DateTimeException;
import java.util.stream.Stream;
import static org.junit.jupiter.params.provider.Arguments.arguments;
import org.mockito.Mockito;

@ExtendWith(MockitoExtension.class)
class InstantConversions_toTimestamp_Test {

    @Mock
    private Converter // not used by the method, but required by signature
    mockConverter;

    private static Stream<Arguments> validInstantProvider() {
        // 1. epoch instant
        Instant epoch = Instant.ofEpochSecond(0, 0);
        Timestamp epochTs = Timestamp.from(epoch);
        // 2. specific instant with nanosecond precision (truncated to ms by Timestamp)
        Instant precise = Instant.parse("2023-08-15T12:34:56.789Z");
        Timestamp preciseTs = Timestamp.from(precise);
        // 3. Instant.now() with a dummy (non‑null) Converter
        Instant now = Instant.now();
        Timestamp nowTs = Timestamp.from(now);
        // Create a dummy Converter using a mocked ConverterOptions (ConverterOptions is abstract)
        ConverterOptions dummyOptions = Mockito.mock(ConverterOptions.class);
        Converter dummyConverter = new Converter(dummyOptions);
        return Stream.of(arguments("Converts the epoch Instant (0 seconds) to a Timestamp", epoch, null, epochTs), arguments("Converts a non‑epoch Instant with nanosecond precision to a Timestamp", precise, null, preciseTs), arguments("Passes a non‑null Converter instance; conversion result is still correct", now, dummyConverter, nowTs));
    }

    private static Stream<Arguments> invalidTypeProvider() {
        return Stream.of(arguments("Providing a java.util.Date should cause ClassCastException", new java.util.Date()), arguments("Supplying a String representation of an instant should trigger ClassCastException", "2023-01-01T00:00:00Z"));
    }

    private static Stream<Arguments> negativeEpochProvider() {
        Instant oneSecondBefore = Instant.ofEpochSecond(-1, 0);
        Instant oneDayBefore = Instant.ofEpochSecond(-86_400, 0);
        return Stream.of(arguments("Converts an Instant one second before the epoch", oneSecondBefore, Timestamp.from(oneSecondBefore)), arguments("Converts an Instant exactly one day before the epoch", oneDayBefore, Timestamp.from(oneDayBefore)));
    }

    private static Stream<Arguments> farFutureProvider() {
        // 9999‑12‑31T23:59:59Z
        Instant maxYear = Instant.ofEpochSecond(253402300799L, 0);
        // 1970‑01‑01T00:00:00.999999999Z (nanosecond part max)
        Instant maxNanos = Instant.ofEpochSecond(0, 999_999_999);
        return Stream.of(arguments("Converts the maximum year supported (9999) within Timestamp range", maxYear, Timestamp.from(maxYear)), arguments("Instant with maximum nanosecond part; Timestamp should truncate to milliseconds (999 ms)", maxNanos, Timestamp.from(maxNanos)));
    }

    private static Stream<Arguments> outOfRangeProvider() {
        Instant tooFarFuture = Instant.ofEpochSecond(Long.MAX_VALUE, 0);
        Instant tooFarPast = Instant.ofEpochSecond(Long.MIN_VALUE, 0);
        return Stream.of(arguments("Instant far beyond the range should cause DateTimeException (future)", tooFarFuture), arguments("Instant far before the epoch should cause DateTimeException (past)", tooFarPast));
    }

    @Test
    void toTimestamp_givenInstant_returnsCorrespondingTimestamp() {
        // GIVEN
        Instant now = Instant.now();
        Timestamp expected = Timestamp.from(now);
        // WHEN
        Timestamp actual = InstantConversions.toTimestamp(now, mockConverter);
        // THEN
        assertEquals(expected, actual, "Timestamp produced from Instant should match Timestamp.from(Instant)");
    }

    @Test
    void toTimestamp_givenNonInstant_throwsClassCastException() {
        // GIVEN
        Object notAnInstant = "2023-01-01T00:00:00Z";
        // WHEN / THEN
        assertThrows(ClassCastException.class, () -> InstantConversions.toTimestamp(notAnInstant, mockConverter), "Passing a non‑Instant object should result in ClassCastException");
    }

    @Test
    void toTimestamp_givenNull_throwsNullPointerException() {
        // GIVEN
        Object nullValue = null;
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> InstantConversions.toTimestamp(nullValue, mockConverter), "Passing null should result in NullPointerException from Timestamp.from(null)");
    }

    /* -------------------------------------------------------------
     *  VALID INSTANT CONVERSIONS
     * ------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("validInstantProvider")
    void toTimestamp_validInstants(String description, Instant from, Converter converter, Timestamp expected) {
        Timestamp actual = InstantConversions.toTimestamp(from, converter);
        assertEquals(expected, actual, description);
    }

    /* -------------------------------------------------------------
     *  INVALID TYPE HANDLING
     * ------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("invalidTypeProvider")
    void toTimestamp_invalidTypes(String description, Object from) {
        assertThrows(ClassCastException.class, () -> InstantConversions.toTimestamp(from, mockConverter), description);
    }

    /* -------------------------------------------------------------
     *  NEGATIVE EPOCH CONVERSIONS
     * ------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("negativeEpochProvider")
    void toTimestamp_negativeEpochs(String description, Instant from, Timestamp expected) {
        Timestamp actual = InstantConversions.toTimestamp(from, mockConverter);
        assertEquals(expected, actual, description);
    }

    /* -------------------------------------------------------------
     *  FAR‑FUTURE CONVERSIONS WITHIN TIMESTAMP RANGE
     * ------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("farFutureProvider")
    void toTimestamp_farFutureInstants(String description, Instant from, Timestamp expected) {
        Timestamp actual = InstantConversions.toTimestamp(from, mockConverter);
        assertEquals(expected, actual, description);
    }

    /* -------------------------------------------------------------
     *  OUT‑OF‑RANGE INSTANT EXCEPTIONS
     * ------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("outOfRangeProvider")
    void toTimestamp_outOfRangeInstants(String description, Instant from) {
        assertThrows(DateTimeException.class, () -> InstantConversions.toTimestamp(from, mockConverter), description);
    }

    /* -------------------------------------------------------------
     *  CONVERTER ARGUMENT IGNORED
     * ------------------------------------------------------------- */
    @Test
    void toTimestamp_converterArgumentIgnored() {
        // GIVEN: a Converter mock that would throw if its convert method is called
        Converter explodingConverter = Mockito.mock(Converter.class);
        Mockito.doAnswer(invocation -> {
            throw new RuntimeException("Converter should not be invoked");
        }).when(explodingConverter).convert(Mockito.any(), Mockito.any());
        Instant instant = Instant.parse("2023-01-01T00:00:00Z");
        Timestamp expected = Timestamp.from(instant);
        // WHEN
        Timestamp actual = InstantConversions.toTimestamp(instant, explodingConverter);
        // THEN
        assertEquals(expected, actual, "The method must ignore the Converter argument and still return the correct Timestamp");
        // Verify that the converter was never used
        Mockito.verifyNoInteractions(explodingConverter);
    }
}
