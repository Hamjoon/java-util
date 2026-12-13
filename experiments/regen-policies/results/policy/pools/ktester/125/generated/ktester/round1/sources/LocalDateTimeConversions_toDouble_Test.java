package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.junit.jupiter.MockitoExtension;
import java.time.*;
import java.sql.Timestamp;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.util.*;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class LocalDateTimeConversions_toDouble_Test {

    /**
     * Converter used for all tests.
     */
    private static Converter converter;

    /**
     * Fixed instant used as the reference for all conversions.
     */
    private static final Instant REFERENCE_INSTANT = Instant.parse("2023-01-01T12:34:56.123456789Z");

    /**
     * Expected double value for {@link #REFERENCE_INSTANT}.
     */
    private static final double EXPECTED_DOUBLE = REFERENCE_INSTANT.getEpochSecond() + REFERENCE_INSTANT.getNano() / 1_000_000_000d;

    @BeforeAll
    static void setupBeforeAll() {
        // Force a deterministic time‑zone for the test suite.
        TimeZone.setDefault(TimeZone.getTimeZone("UTC"));
        // Initialise a plain Converter (no special options needed for these tests).
        // Converter requires a ConverterOptions instance.
//         converter = new Converter(new ConverterOptions());
    }

    @AfterAll
    static void teardownAfterAll() {
        // Reset the default time‑zone to avoid side‑effects on other tests.
        TimeZone.setDefault(null);
    }

    /**
     * Supplies the arguments for {@link #toDouble_supportedSources(String, Object, double)}.
     *
     * The expected double values are calculated using the same epoch‑second + nanosecond
     * logic that {@link LocalDateTimeConversions#toDouble(Object, Converter)} ultimately uses.
     */
    private static Stream<Arguments> supportedSourceProvider() {
        // Base instant used in the JSON examples (2020‑09‑13T12:26:40.123456789Z)
        Instant baseInstant = Instant.ofEpochSecond(1_600_000_000L, 123_456_789L);
        double baseDouble = baseInstant.getEpochSecond() + baseInstant.getNano() / 1_000_000_000d;
        // OffsetDateTime with -05:00 offset – the epoch seconds are shifted forward by 5 h.
        OffsetDateTime offsetMinus5 = OffsetDateTime.of(2020, 9, 13, 12, 26, 40, 123_456_789, ZoneOffset.ofHours(-5));
        double offsetMinus5Double = offsetMinus5.toInstant().getEpochSecond() + offsetMinus5.toInstant().getNano() / 1_000_000_000d;
        return Stream.of(Arguments.of("java.util.Date (epoch millis)", new Date(1_600_000_000_000L), 1_600_000_000.0), Arguments.of("Instant with nanoseconds", baseInstant, baseDouble), Arguments.of("java.sql.Timestamp with nanos", Timestamp.valueOf("2020-09-13 12:26:40.123456789"), baseDouble), Arguments.of("LocalDateTime (treated as UTC)", LocalDateTime.of(2020, 9, 13, 12, 26, 40, 123_456_789), baseDouble), Arguments.of("ZonedDateTime UTC", ZonedDateTime.of(2020, 9, 13, 12, 26, 40, 123_456_789, ZoneOffset.UTC), baseDouble), Arguments.of("OffsetDateTime -05:00", offsetMinus5, offsetMinus5Double), Arguments.of("LocalDate (midnight UTC)", LocalDate.of(2020, 9, 13), 1_600_000_000.0), Arguments.of("LocalTime (treated as time‑of‑day on epoch date)", LocalTime.of(12, 26, 40, 123_456_789), 44_740.1234568), Arguments.of("Calendar UTC", utcCalendarWithMillis(1_600_000_000_000L), 1_600_000_000.0), Arguments.of("AtomicLong epoch millis", new AtomicLong(1_600_000_000_000L), 1_600_000_000.0));
    }

    /**
     * Helper that creates a {@link Calendar} set to UTC and the supplied epoch‑millis.
     */
    private static Calendar utcCalendarWithMillis(long epochMilli) {
        Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        cal.setTimeInMillis(epochMilli);
        return cal;
    }

    /**
     * Verify that {@code toDouble} correctly converts a variety of source types
     * to the expected double representation of the same instant.
     */
    @Test
    void toDouble_convertsVariousSourcesToExpectedDouble() {
        // Instant itself
        assertEquals(EXPECTED_DOUBLE, LocalDateTimeConversions.toDouble(REFERENCE_INSTANT, converter), "Instant conversion failed");
        // java.util.Date
        Date date = Date.from(REFERENCE_INSTANT);
        assertEquals(EXPECTED_DOUBLE, LocalDateTimeConversions.toDouble(date, converter), "Date conversion failed");
        // java.sql.Timestamp
        Timestamp timestamp = Timestamp.from(REFERENCE_INSTANT);
        assertEquals(EXPECTED_DOUBLE, LocalDateTimeConversions.toDouble(timestamp, converter), "Timestamp conversion failed");
        // Long epoch milliseconds
        Long epochMilli = REFERENCE_INSTANT.toEpochMilli();
        double expectedFromLong = epochMilli / 1_000d;
        assertEquals(expectedFromLong, LocalDateTimeConversions.toDouble(epochMilli, converter), "Long (epoch milli) conversion failed");
        // LocalDateTime (treated as UTC for the test)
        LocalDateTime ldt = LocalDateTime.ofInstant(REFERENCE_INSTANT, ZoneOffset.UTC);
        assertEquals(EXPECTED_DOUBLE, LocalDateTimeConversions.toDouble(ldt, converter), "LocalDateTime conversion failed");
        // ZonedDateTime (UTC)
        ZonedDateTime zdt = REFERENCE_INSTANT.atZone(ZoneOffset.UTC);
        assertEquals(EXPECTED_DOUBLE, LocalDateTimeConversions.toDouble(zdt, converter), "ZonedDateTime conversion failed");
        // OffsetDateTime (UTC)
        OffsetDateTime odt = REFERENCE_INSTANT.atOffset(ZoneOffset.UTC);
        assertEquals(EXPECTED_DOUBLE, LocalDateTimeConversions.toDouble(odt, converter), "OffsetDateTime conversion failed");
    }

    /**
     * Verify that a {@code null} source yields {@code 0.0} (the Converter's
     * contract for numeric primitives when the source is {@code null}).
     */
    @Test
    void toDouble_nullSourceReturnsZero() {
        assertEquals(0.0, LocalDateTimeConversions.toDouble(null, converter), "Null source should convert to 0.0");
    }

    /**
     * Parameterised test that verifies conversion of every supported source type
     * listed in the JSON test‑case group “Supported source types for toDouble”.
     */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("supportedSourceProvider")
    void toDouble_supportedSources(String description, Object source, double expected) {
        double actual = LocalDateTimeConversions.toDouble(source, converter);
        assertEquals(expected, actual, 1e-9, description);
    }

    @Test
    void toDouble_nullConverterThrowsNPE() {
        assertThrows(NullPointerException.class, () -> LocalDateTimeConversions.toDouble(new Date(1_600_000_000_000L), null), "A null Converter should cause NullPointerException");
    }

//     @Test
//     void toDouble_unsupportedStringThrowsConversionException() {
//         assertThrows(ConversionException.class, () -> LocalDateTimeConversions.toDouble("2020-09-13T12:26:40Z", converter), "String source should trigger ConversionException");
//     }

//     @Test
//     void toDouble_unsupportedIntegerThrowsConversionException() {
//         assertThrows(ConversionException.class, () -> LocalDateTimeConversions.toDouble(Integer.valueOf(12345), converter), "Integer source should trigger ConversionException");
//     }

//     @Test
//     void toDouble_unsupportedCollectionThrowsConversionException() {
//         List<Instant> list = Arrays.asList(Instant.now(), Instant.now());
//         assertThrows(ConversionException.class, () -> LocalDateTimeConversions.toDouble(list, converter), "Collection source should trigger ConversionException");
//     }
}