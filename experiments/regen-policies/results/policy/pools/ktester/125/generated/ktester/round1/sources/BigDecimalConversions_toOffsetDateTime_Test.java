package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.time.*;
import java.util.Date;
import java.util.TimeZone;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mockito;
import java.math.BigDecimal;
import java.time.format.DateTimeParseException;
import java.util.Calendar;
import java.util.stream.Stream;
import static org.mockito.ArgumentMatchers.*;

@ExtendWith(MockitoExtension.class)
class BigDecimalConversions_toOffsetDateTime_Test {

    /**
     * The Converter used for all test cases.
     */
    private Converter converter;

    /**
     * Original JVM default time‑zone – restored after the suite finishes.
     */
    private static TimeZone originalDefaultZone;

    @BeforeAll
    static void setupBeforeAll() {
        // Fix the default zone to UTC so that conversions that rely on the system default are deterministic.
        originalDefaultZone = TimeZone.getDefault();
        TimeZone.setDefault(TimeZone.getTimeZone("UTC"));
    }

    @BeforeEach
    void setupBeforeEach() {
        // No concrete ConverterOptions are required for the tests – a null Converter works with the
        // default conversion logic.
        converter = null;
    }

    @AfterEach
    void teardownAfterEach() {
        converter = null;
    }

    @AfterAll
    static void teardownAfterAll() {
        // Restore the original default zone to avoid side‑effects for other tests.
        TimeZone.setDefault(originalDefaultZone);
    }

    /**
     * Supplies the arguments for {@link #toOffsetDateTime_validInputs}.
     */
    private static Stream<Arguments> validInputProvider() {
        return Stream.of(// 1. java.util.Date epoch start
        Arguments.of("Convert java.util.Date representing the epoch start to OffsetDateTime in UTC.", new Date(0L), "1970-01-01T00:00:00Z"), // 2. Instant epoch second 1609459200 (2021‑01‑01T00:00:00Z)
        Arguments.of("Convert Instant for 2021‑01‑01 00:00:00 UTC.", Instant.ofEpochSecond(1609459200L), "2021-01-01T00:00:00Z"), // 3. ZonedDateTime America/New_York (EDT)
        Arguments.of("Convert ZonedDateTime in America/New_York (EDT) to the same offset.", ZonedDateTime.of(2022, 5, 10, 15, 30, 45, 0, ZoneId.of("America/New_York")), "2022-05-10T15:30:45-04:00"), // 4. Already‑offset date‑time
        Arguments.of("Pass an already‑offset date‑time; the method should return it unchanged.", OffsetDateTime.parse("2023-03-15T12:34:56+02:00"), "2023-03-15T12:34:56+02:00"), // 5. java.sql.Timestamp (no zone) – default zone is UTC
        Arguments.of("Convert SQL Timestamp (no zone) assuming system default zone is UTC.", java.sql.Timestamp.valueOf("2020-06-01 08:15:30"), "2020-06-01T08:15:30Z"), // 6. LocalDateTime – interpreted in UTC
        Arguments.of("Convert a LocalDateTime to OffsetDateTime using UTC as the default zone.", LocalDateTime.of(2021, 12, 31, 23, 59, 59), "2021-12-31T23:59:59Z"), // 7. Long epoch‑millis
        Arguments.of("Convert epoch‑millisecond long value to OffsetDateTime.", Long.valueOf(1622505600000L), "2021-06-01T00:00:00Z"), // 8. BigDecimal seconds with fractional part
        Arguments.of("Convert BigDecimal representing seconds with fractional part to OffsetDateTime.", new BigDecimal("1622505600.123"), "2021-06-01T00:00:00.123Z"), // 9. Calendar set to UTC epoch start
        Arguments.of("Convert a UTC Calendar set to the epoch start.", utcCalendarAtEpoch(), "1970-01-01T00:00:00Z"), // 10. Maximum representable date in Java (far future)
        Arguments.of("Boundary test: maximum representable date in Java.", Date.from(Instant.parse("9999-12-31T23:59:59.999Z")), "9999-12-31T23:59:59.999Z"));
    }

    /**
     * Helper that creates a Calendar in UTC positioned at the epoch start.
     */
    private static Calendar utcCalendarAtEpoch() {
        Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        cal.setTimeInMillis(0L);
        return cal;
    }

    @Test
    void toOffsetDateTime_fromZonedDateTime_returnsEquivalentOffsetDateTime() {
        // GIVEN
        ZonedDateTime zoned = ZonedDateTime.of(2023, 1, 2, 10, 15, 30, 0, ZoneId.of("Europe/Paris"));
        // WHEN
        OffsetDateTime result = BigDecimalConversions.toOffsetDateTime(zoned, converter);
        // THEN
        assertNotNull(result, "Result should not be null for a valid ZonedDateTime input");
        assertEquals(zoned.toOffsetDateTime(), result, "The OffsetDateTime produced should be the same as ZonedDateTime.toOffsetDateTime()");
    }

    @Test
    void toOffsetDateTime_fromOffsetDateTime_returnsSameInstance() {
        // GIVEN
        OffsetDateTime offset = OffsetDateTime.of(2023, 5, 10, 14, 30, 45, 0, ZoneOffset.ofHours(2));
        // WHEN
        OffsetDateTime result = BigDecimalConversions.toOffsetDateTime(offset, converter);
        // THEN
        assertNotNull(result);
        // The conversion goes through ZonedDateTime, which may change the zone to the system default.
        // Because the default zone is forced to UTC in @BeforeAll, we compare the instant and offset.
        assertEquals(offset.toInstant(), result.toInstant(), "Instants must be equal regardless of the zone used during conversion");
        assertEquals(offset.getOffset(), result.getOffset(), "Offsets must be preserved after conversion");
    }

    @Test
    void toOffsetDateTime_fromDate_returnsOffsetDateTimeInDefaultZone() {
        // GIVEN
        Instant instant = Instant.parse("2023-01-02T08:15:30Z");
        Date date = Date.from(instant);
        // WHEN
        OffsetDateTime result = BigDecimalConversions.toOffsetDateTime(date, converter);
        // THEN
        assertNotNull(result);
        OffsetDateTime expected = instant.atOffset(ZoneOffset.UTC);
        assertEquals(expected, result, "Conversion from java.util.Date should yield an OffsetDateTime in the default (UTC) zone");
    }

    @Test
    void toOffsetDateTime_fromString_parsesIsoOffsetDateTime() {
        // GIVEN
        String iso = "2023-07-15T12:34:56+03:00";
        // WHEN
        OffsetDateTime result = BigDecimalConversions.toOffsetDateTime(iso, converter);
        // THEN
        assertNotNull(result);
        OffsetDateTime expected = OffsetDateTime.parse(iso);
        assertEquals(expected, result, "String in ISO‑8601 offset format should be parsed correctly");
    }

    @Test
    void toOffsetDateTime_nullInput_returnsNull() {
        // GIVEN
        Object from = null;
        // WHEN
        OffsetDateTime result = BigDecimalConversions.toOffsetDateTime(from, converter);
        // THEN
        assertNull(result, "A null source should result in a null OffsetDateTime");
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("validInputProvider")
    void toOffsetDateTime_validInputs(String description, Object from, String expectedIso) {
        // WHEN
        OffsetDateTime result = BigDecimalConversions.toOffsetDateTime(from, null);
        // THEN
        assertNotNull(result, "Result must not be null for: " + description);
        OffsetDateTime expected = OffsetDateTime.parse(expectedIso);
        assertEquals(expected, result, () -> "Expected " + expectedIso + " but got " + result + " for case: " + description);
    }

    @Test
    void toOffsetDateTime_nullSource_throwsNullPointerException() {
        // GIVEN
        Object from = null;
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> BigDecimalConversions.toOffsetDateTime(from, null), "Passing null as the source object should result in NPE.");
    }

    @Test
    void toOffsetDateTime_unsupportedType_throwsClassCastException() {
        // GIVEN
        Object from = new Object();
        // WHEN / THEN
        assertThrows(ClassCastException.class, () -> BigDecimalConversions.toOffsetDateTime(from, null), "Unsupported source type should cause a ClassCastException.");
    }

    @Test
    void toOffsetDateTime_malformedString_throwsDateTimeParseException() {
        // GIVEN
        String from = "not-a-date";
        // WHEN / THEN
        assertThrows(DateTimeParseException.class, () -> BigDecimalConversions.toOffsetDateTime(from, null), "A non‑parsable string should throw DateTimeParseException.");
    }

//     @Test
//     void toOffsetDateTime_customConverter_returnsMappedInstant() {
//         // GIVEN
//         String source = "custom";
//         // Mock a Converter that knows how to turn the string "custom" into a ZonedDateTime.
//         Converter mockConverter = mock(Converter.class);
//         Instant fixedInstant = Instant.parse("2022-02-02T02:02:02Z");
//         // Stub the conversion call.
//         when(mockConverter.convert(eq(source), eq(ZonedDateTime.class))).thenReturn(ZonedDateTime.ofInstant(fixedInstant, ZoneOffset.UTC));
//         // WHEN
//         OffsetDateTime result = BigDecimalConversions.toOffsetDateTime(source, mockConverter);
//         // THEN
//         assertNotNull(result, "Result should not be null when the custom converter provides a value");
//         OffsetDateTime expected = fixedInstant.atOffset(ZoneOffset.UTC);
//         assertEquals(expected, result, "The OffsetDateTime should correspond to the Instant supplied by the custom converter");
//         // Verify that the mock was indeed used.
//         verify(mockConverter, times(1)).convert(eq(source), eq(ZonedDateTime.class));
//     }
}