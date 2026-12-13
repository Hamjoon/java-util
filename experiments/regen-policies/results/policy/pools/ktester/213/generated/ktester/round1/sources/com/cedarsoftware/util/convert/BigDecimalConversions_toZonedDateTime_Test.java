package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.junit.jupiter.MockitoExtension;
import java.time.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mock;
import java.math.BigDecimal;
import java.sql.Timestamp;
import java.util.*;
import java.util.stream.Stream;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.provider.Arguments;

@ExtendWith(MockitoExtension.class)
class BigDecimalConversions_toZonedDateTime_Test {

    /**
     * The zone that will be used for all conversions in the tests.
     */
    private static final ZoneId TEST_ZONE = ZoneId.of("UTC");

    /**
     * Converter instance shared by the test methods.
     */
    private Converter converter;

    /**
     * Holds a single test case definition.
     */
    private static final class TestCase {

        final String group;

        final Object from;

        final ZoneId zone;

        // either a ZonedDateTime string or an exception class name
        final String expected;

        final String description;

        TestCase(String group, Object from, ZoneId zone, String expected, String description) {
            this.group = group;
            this.from = from;
            this.zone = zone;
            this.expected = expected;
            this.description = description;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Use a mock Converter that returns the test zone via its options.
        converter = mock(Converter.class);
        ConverterOptions mockOptions = mock(ConverterOptions.class);
        when(converter.getOptions()).thenReturn(mockOptions);
        when(mockOptions.getZoneId()).thenReturn(TEST_ZONE);
    }

    /**
     * Provides all test cases as a stream of arguments for the parameterised test.
     */
//     private static Stream<Arguments> testCases() {
//         List<TestCase> cases = new ArrayList<>();
//         // ----- Valid conversions – Instant -----
//         cases.add(new TestCase("Valid conversions – Instant", Instant.parse("2023-03-15T12:30:45Z"), ZoneId.of("UTC"), "2023-03-15T12:30:45Z[UTC]", "Converts an Instant directly to ZonedDateTime using the converter's zone (UTC)."));
//         // ----- Valid conversions – java.util.Date -----
//         cases.add(new TestCase("Valid conversions – java.util.Date", Date.from(Instant.parse("2022-01-01T08:00:00Z")), ZoneId.of("America/New_York"), "2022-01-01T03:00:00-05:00[America/New_York]", "Converts a java.util.Date (epoch‑millis) to ZonedDateTime in the New York time‑zone."));
//         // ----- Valid conversions – java.sql.Timestamp -----
//         cases.add(new TestCase("Valid conversions – java.sql.Timestamp", Timestamp.valueOf("2021-12-31 23:59:59"), ZoneId.of("Europe/Paris"), "2021-12-31T23:59:59+01:00[Europe/Paris]", "Converts a Timestamp (no zone information) to ZonedDateTime using the converter's zone (Paris)."));
//         // ----- Valid conversions – Long epoch‑millis -----
//         cases.add(new TestCase("Valid conversions – Long epoch‑millis", Long.valueOf(Instant.parse("1970-01-01T00:00:00Z").toEpochMilli()), ZoneId.of("Asia/Tokyo"), "1970-01-01T09:00:00+09:00[Asia/Tokyo]", "Converts a Long representing epoch‑millis to ZonedDateTime in Tokyo."));
//         // ----- Valid conversions – LocalDateTime -----
//         cases.add(new TestCase("Valid conversions – LocalDateTime", LocalDateTime.of(2020, 2, 29, 12, 0, 0), ZoneId.of("UTC"), "2020-02-29T12:00:00Z[UTC]", "Converts a LocalDateTime (no offset) to ZonedDateTime using the converter's UTC zone."));
//         // ----- Valid conversions – OffsetDateTime -----
//         cases.add(new TestCase("Valid conversions – OffsetDateTime", OffsetDateTime.parse("2024-07-01T15:45:30+02:00"), ZoneId.of("Europe/London"), "2024-07-01T14:45:30Z[Europe/London]", "Converts an OffsetDateTime to an instant first, then applies the converter's zone (London)."));
//         // ----- Null handling -----
//         cases.add(new TestCase("Null handling", null, ZoneId.of("UTC"), NullPointerException.class.getName(), "Passing a null source object should result in a NullPointerException."));
//         // This case tests a null converter; we signal it by using a null zone.
//         cases.add(new TestCase("Null handling", Instant.now(), null, NullPointerException.class.getName(), "Passing a null Converter should also raise a NullPointerException."));
//         // ----- Unsupported type -----
//         cases.add(new TestCase("Unsupported type", "not a date type", ZoneId.of("UTC"), ConversionException.class.getName(), "A source object of an unsupported type (String) should cause a ConversionException."));
//         // ----- Valid conversions – java.sql.Date -----
//         cases.add(new TestCase("Valid conversions – java.sql.Date", java.sql.Date.valueOf(LocalDate.of(2023, 5, 10)), ZoneId.of("Europe/London"), "2023-05-10T00:00:00+01:00[Europe/London]", "java.sql.Date represents a date at midnight UTC; converting it should treat the epoch‑millis as UTC and then apply the converter's London zone."));
//         // ----- Valid conversions – java.util.Calendar -----
//         Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("America/Los_Angeles"));
//         cal.set(2022, Calendar.MARCH, 14, 9, 30, 0);
//         cal.set(Calendar.MILLISECOND, 0);
//         cases.add(new TestCase("Valid conversions – java.util.Calendar", cal, ZoneId.of("Asia/Kolkata"), "2022-03-14T22:00:00+05:30[Asia/Kolkata]", "Calendar holds a moment in Los Angeles (UTC‑8). Converting should first obtain the Instant, then represent it in the converter's Kolkata zone (+05:30)."));
//         // ----- Valid conversions – LocalDate -----
//         cases.add(new TestCase("Valid conversions – LocalDate", LocalDate.of(2000, 1, 1), ZoneId.of("UTC"), "2000-01-01T00:00:00Z[UTC]", "LocalDate has no time component; conversion treats it as start‑of‑day in the converter's zone (UTC)."));
//         // ----- Valid conversions – ZonedDateTime input -----
//         cases.add(new TestCase("Valid conversions – ZonedDateTime input", ZonedDateTime.of(2021, 12, 31, 23, 0, 0, 0, ZoneId.of("America/New_York")), ZoneId.of("Europe/Berlin"), "2022-01-01T05:00:00+01:00[Europe/Berlin]", "ZonedDateTime is first turned into an Instant (UTC), then re‑zoned to Berlin, shifting the clock accordingly."));
//         // ----- Valid conversions – Edge epoch‑millis (Long.MAX_VALUE) -----
//         cases.add(new TestCase("Valid conversions – Edge epoch‑millis (Long.MAX_VALUE)", Long.valueOf(Long.MAX_VALUE), ZoneId.of("UTC"), "292278994-08-17T07:12:55.807Z[UTC]", "Tests the upper bound of epoch‑millis handling; the resulting instant should be the maximum representable date/time in UTC."));
//         // ----- Valid conversions – Negative epoch‑millis (pre‑1970) -----
//         cases.add(new TestCase("Valid conversions – Negative epoch‑millis (pre‑1970)", Long.valueOf(-1234567890123L), ZoneId.of("America/Chicago"), "1930-11-18T08:28:29.877-06:00[America/Chicago]", "Ensures that negative epoch‑millis (dates before 1970) are correctly converted and the converter's zone offset is applied."));
//         // ----- Unsupported type – Integer -----
//         cases.add(new TestCase("Unsupported type – Integer", Integer.valueOf(42), ZoneId.of("UTC"), ConversionException.class.getName(), "An Integer is not a supported temporal type; conversion should raise a ConversionException."));
//         // ----- Unsupported type – Custom object -----
//         cases.add(new TestCase("Unsupported type – Custom object", new Object(), ZoneId.of("UTC"), ConversionException.class.getName(), "A generic Object should also trigger a ConversionException."));
//         // Convert the list into JUnit Arguments
//         return cases.stream().map(tc -> Arguments.of(tc.group, tc.from, tc.zone, tc.expected, tc.description));
//     }

    /**
     * Verify that an {@link Instant} source is correctly converted to a {@link ZonedDateTime}
     * using the zone supplied by the {@link Converter}.
     */
    @Test
    void toZonedDateTime_fromInstant() {
        Instant instant = Instant.parse("2023-01-01T12:34:56Z");
        ZonedDateTime result = BigDecimalConversions.toZonedDateTime(instant, converter);
        assertEquals(instant.atZone(TEST_ZONE), result, "The ZonedDateTime should be the Instant at the Converter's zone");
    }

    /**
     * Verify that a {@link java.util.Date} source is correctly converted to a {@link ZonedDateTime}.
     */
    @Test
    void toZonedDateTime_fromDate() {
        Instant instant = Instant.parse("2022-06-15T08:15:30Z");
        Date date = Date.from(instant);
        ZonedDateTime result = BigDecimalConversions.toZonedDateTime(date, converter);
        assertEquals(instant.atZone(TEST_ZONE), result, "The ZonedDateTime derived from Date should match the Instant at the Converter's zone");
    }

    /**
     * Verify that a {@link java.sql.Timestamp} source is correctly converted to a {@link ZonedDateTime}.
     */
    @Test
    void toZonedDateTime_fromTimestamp() {
        Instant instant = Instant.parse("2021-12-31T23:59:59Z");
        java.sql.Timestamp ts = java.sql.Timestamp.from(instant);
        ZonedDateTime result = BigDecimalConversions.toZonedDateTime(ts, converter);
        assertEquals(instant.atZone(TEST_ZONE), result, "The ZonedDateTime derived from Timestamp should match the Instant at the Converter's zone");
    }

    /**
     * Verify that a {@link java.math.BigDecimal} representing epoch seconds (including fractional part)
     * is correctly converted to a {@link ZonedDateTime}.
     */
    @Test
    void toZonedDateTime_fromBigDecimal() {
        // 1,640,995,200.123 seconds since the epoch → 2022-01-01T00:00:00.123Z
        BigDecimal bd = new BigDecimal("1640995200.123");
        ZonedDateTime result = BigDecimalConversions.toZonedDateTime(bd, converter);
        // whole seconds
        long seconds = bd.longValue();
        // fractional part
        BigDecimal fractional = bd.remainder(BigDecimal.ONE);
        // convert to nanoseconds
        long nanos = fractional.movePointRight(9).longValue();
        Instant expectedInstant = Instant.ofEpochSecond(seconds, nanos);
        assertEquals(expectedInstant.atZone(TEST_ZONE), result, "BigDecimal should be interpreted as epoch seconds with nanos and converted to ZonedDateTime");
    }

    /**
     * Executes each test case.
     *
     * @param group        the logical group name (used only for readability)
     * @param from         the source object to be converted
     * @param zone         the zone that the mock {@link Converter} should return
     * @param expectedSpec either a ZonedDateTime string or a fully‑qualified exception class name
     * @param description  human‑readable description of the case
     */
    @ParameterizedTest(name = "[{index}] {0}: {4}")
    @MethodSource("testCases")
    void toZonedDateTime_cases(String group, Object from, ZoneId zone, String expectedSpec, String description) {
        // ----------------------------------------------------------------------
        // Prepare a mock Converter that returns the required ZoneId (if any).
        // ----------------------------------------------------------------------
        Converter mockConverter = null;
        if (zone != null) {
            mockConverter = mock(Converter.class);
            ConverterOptions mockOptions = mock(ConverterOptions.class);
            when(mockConverter.getOptions()).thenReturn(mockOptions);
            when(mockOptions.getZoneId()).thenReturn(zone);
        }
        // ----------------------------------------------------------------------
        // Determine whether the expected outcome is a ZonedDateTime or an exception.
        // ----------------------------------------------------------------------
        boolean expectException = expectedSpec.startsWith("java.") || expectedSpec.startsWith("com.cedarsoftware.");
        if (expectException) {
            // Resolve the exception class.
            Class<? extends Throwable> exClass;
            try {
                exClass = (Class<? extends Throwable>) Class.forName(expectedSpec);
            } catch (ClassNotFoundException e) {
                fail("Unable to load expected exception class: " + expectedSpec, e);
                return;
            }
            // If the test case is the "null converter" case (zone == null), pass null as converter.
            if (zone == null) {
                assertThrows(exClass, () -> BigDecimalConversions.toZonedDateTime(from, null), "Expected exception for case: " + description);
            } else {
                assertThrows(exClass, () -> BigDecimalConversions.toZonedDateTime(from, mockConverter), "Expected exception for case: " + description);
            }
        } else {
            // Expected a ZonedDateTime – parse it.
            ZonedDateTime expectedZdt = ZonedDateTime.parse(expectedSpec);
            assertNotNull(mockConverter, "Converter must not be null for successful conversion cases.");
            ZonedDateTime actual = BigDecimalConversions.toZonedDateTime(from, mockConverter);
            assertEquals(expectedZdt, actual, () -> "Incorrect conversion for case: " + description);
        }
    }
}