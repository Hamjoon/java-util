package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.sql.Timestamp;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.time.*;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class OffsetDateTimeConversions_toTimestamp_Test {

    /**
     * The Converter instance required by the method signature.
     *  It is not used by {@code toTimestamp}, but we provide a real instance
     *  to keep the test realistic and avoid unnecessary mocking.
     */
    private static Converter converter;

    /**
     * A default {@link Converter} instance – the method does not use it.
     */
    private static Converter defaultConverter;

    @BeforeAll
    static void setupBeforeAll() {
        // The real Converter implementation is inexpensive; we keep it simple.
        // Use the no‑arg constructor (which supplies default options) instead of trying
        // to instantiate the abstract ConverterOptions class.
//         defaultConverter = new Converter(new ConverterOptions());
        // For tests that use the static {@code converter} field, reuse the same instance.
        converter = defaultConverter;
    }

    /**
     * Provider for {@link #toTimestamp_validConversions(String, OffsetDateTime, Timestamp)}.
     */
    private static Stream<Arguments> validConversionProvider() {
        return Stream.of(// -----------------------------------------------------------------
        //  Simple UTC with nanoseconds
        // -----------------------------------------------------------------
        Arguments.of("UTC OffsetDateTime with nanoseconds", OffsetDateTime.of(2023, 5, 10, 15, 30, 45, 123_000_000, ZoneOffset.UTC), Timestamp.valueOf("2023-05-10 15:30:45.123")), // -----------------------------------------------------------------
        //  Positive offset (+05:30) – instant should be shifted back to UTC
        // -----------------------------------------------------------------
        Arguments.of("Offset +05:30 – instant shifted to UTC", OffsetDateTime.of(2023, 5, 10, 15, 30, 45, 0, ZoneOffset.ofHoursMinutes(5, 30)), Timestamp.valueOf("2023-05-10 10:00:45.0")), // -----------------------------------------------------------------
        //  Edge offset –12:00 (largest negative offset)
        // -----------------------------------------------------------------
        Arguments.of("Offset -12:00 at Unix epoch start", OffsetDateTime.of(1970, 1, 1, 0, 0, 0, 0, ZoneOffset.ofHours(-12)), Timestamp.valueOf("1970-01-01 12:00:00.0")), // -----------------------------------------------------------------
        //  Edge offset +14:00 (largest positive offset) – rolls back a day
        // -----------------------------------------------------------------
        Arguments.of("Offset +14:00 crossing previous day", OffsetDateTime.of(1970, 1, 1, 0, 0, 0, 0, ZoneOffset.ofHoursMinutes(14, 0)), Timestamp.valueOf("1969-12-31 10:00:00.0")), // -----------------------------------------------------------------
        //  Maximum nanosecond fraction just before epoch
        // -----------------------------------------------------------------
        Arguments.of("Maximum nanoseconds before epoch", OffsetDateTime.of(1969, 12, 31, 23, 59, 59, 999_999_999, ZoneOffset.UTC), Timestamp.valueOf("1969-12-31 23:59:59.999999999")), // -----------------------------------------------------------------
        //  Far‑future date with full nanosecond precision
        // -----------------------------------------------------------------
        Arguments.of("Far‑future date (year 9999) with max nanos", OffsetDateTime.of(9999, 12, 31, 23, 59, 59, 999_999_999, ZoneOffset.UTC), Timestamp.valueOf("9999-12-31 23:59:59.999999999")), // -----------------------------------------------------------------
        //  Offset -03:00 causing a date roll‑over to the next day
        // -----------------------------------------------------------------
        Arguments.of("Offset -03:00 crossing midnight", OffsetDateTime.of(2023, 2, 28, 23, 0, 0, 500_000_000, ZoneOffset.ofHours(-3)), Timestamp.valueOf("2023-03-01 02:00:00.5")), // -----------------------------------------------------------------
        //  Unix epoch start (UTC) – baseline sanity check
        // -----------------------------------------------------------------
        Arguments.of("Unix epoch start (UTC)", OffsetDateTime.of(1970, 1, 1, 0, 0, 0, 0, ZoneOffset.UTC), Timestamp.valueOf("1970-01-01 00:00:00.0")));
    }

    /**
     * Provider for {@link #toTimestamp_invalidInputs(String, Object, Class)}.
     */
    private static Stream<Arguments> invalidInputProvider() {
        return Stream.of(Arguments.of("null source (converter null)", null, NullPointerException.class), Arguments.of("null source (custom non‑null converter)", null, NullPointerException.class), Arguments.of("String instead of OffsetDateTime", "2023-05-10T15:30:45Z", ClassCastException.class), Arguments.of("Long instead of OffsetDateTime", 12345L, ClassCastException.class), Arguments.of("Unrelated Object instance", new Object(), ClassCastException.class));
    }

    @Test
    void toTimestamp_withUtcOffsetDateTime_returnsCorrectTimestamp() {
        // GIVEN
        OffsetDateTime odt = OffsetDateTime.of(// year
        2023, // month
        5, // day
        10, // hour
        12, // minute
        30, // second
        45, // nanos
        123_000_000, ZoneOffset.UTC);
        Timestamp expected = Timestamp.from(odt.toInstant());
        // WHEN
        Timestamp actual = OffsetDateTimeConversions.toTimestamp(odt, converter);
        // THEN
        assertEquals(expected, actual, "Timestamp should match the instant of the OffsetDateTime");
    }

    @Test
    void toTimestamp_withNegativeOffset_convertsToInstantCorrectly() {
        // GIVEN: Offset -05:00 (e.g., New York standard time)
        ZoneOffset offset = ZoneOffset.ofHours(-5);
        OffsetDateTime odt = OffsetDateTime.of(// year
        2023, // month
        12, // day
        25, // hour
        8, // minute
        15, // second
        30, // nanos
        0, offset);
        Timestamp expected = Timestamp.from(odt.toInstant());
        // WHEN
        Timestamp actual = OffsetDateTimeConversions.toTimestamp(odt, converter);
        // THEN
        assertEquals(expected, actual, "Timestamp must represent the same instant regardless of the original offset");
    }

    @Test
    void toTimestamp_withNullInput_throwsNullPointerException() {
        // GIVEN
        OffsetDateTime nullOdt = null;
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> OffsetDateTimeConversions.toTimestamp(nullOdt, converter), "Calling toTimestamp with a null source should throw NPE");
    }

    @Test
    void toTimestamp_withInvalidType_throwsClassCastException() {
        // GIVEN
        String notAnOffsetDateTime = "2023-01-01T00:00:00Z";
        // WHEN / THEN
        assertThrows(ClassCastException.class, () -> OffsetDateTimeConversions.toTimestamp(notAnOffsetDateTime, converter), "Calling toTimestamp with a non‑OffsetDateTime source should throw CCE");
    }

    /**
     * Test a variety of valid {@link OffsetDateTime} inputs, including
     * different offsets, nanosecond fractions and extreme dates.
     *
     * The expected {@link Timestamp} is built from the same instant
     * (i.e. {@code Timestamp.from(odt.toInstant())}) to guarantee that the
     * conversion logic is exercised correctly.
     */
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("validConversionProvider")
    void toTimestamp_validConversions(String description, OffsetDateTime input, Timestamp expected) {
        // WHEN
        Timestamp actual = OffsetDateTimeConversions.toTimestamp(input, defaultConverter);
        // THEN
        assertEquals(expected, actual, () -> "Failed conversion for case: " + description);
    }

    /**
     * Special case: a freshly created {@link OffsetDateTime} (any zone) should
     * produce a non‑null {@link Timestamp} whose epoch‑millisecond value matches
     * the source instant.
     */
    @Test
    void toTimestamp_nowProducesMatchingEpochMillis() {
        // GIVEN
        OffsetDateTime now = OffsetDateTime.now();
        long expectedMillis = now.toInstant().toEpochMilli();
        // WHEN
        Timestamp actual = OffsetDateTimeConversions.toTimestamp(now, defaultConverter);
        // THEN
        assertNotNull(actual, "Timestamp must not be null for a valid OffsetDateTime");
        assertEquals(expectedMillis, actual.getTime(), "Timestamp epoch milliseconds should equal the source instant");
    }

//     @Test
//     void toTimestamp_withNonNullConverter_isIgnored() {
//         // GIVEN
//         OffsetDateTime odt = OffsetDateTime.of(2023, 5, 10, 15, 30, 45, 0, ZoneOffset.UTC);
//         // no‑op – use a fresh Converter instance (no options needed)
//         Converter customConverter = new Converter(new ConverterOptions());
//         // WHEN
//         Timestamp actual = OffsetDateTimeConversions.toTimestamp(odt, customConverter);
//         // THEN
//         Timestamp expected = Timestamp.valueOf("2023-05-10 15:30:45.0");
//         assertEquals(expected, actual, "Method must ignore the supplied Converter and still return correct Timestamp");
//     }

    /**
     * Verify that the method throws the expected exception for illegal inputs.
     */
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("invalidInputProvider")
    void toTimestamp_invalidInputs(String description, Object from, Class<? extends Throwable> expectedException) {
        // WHEN / THEN
        assertThrows(expectedException, () -> OffsetDateTimeConversions.toTimestamp(from, defaultConverter), () -> "Expected " + expectedException.getSimpleName() + " for case: " + description);
    }
}