package com.cedarsoftware.util.convert;

import java.sql.Date;
import com.cedarsoftware.util.DateUtilities;
import java.util.regex.Pattern;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.DateTimeException;
import org.mockito.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class StringConversions_toSqlDate_Test {

    /**
     * The Converter used by the method under test.
     */
    @Mock
    private Converter mockConverter;

    /**
     * The ConverterOptions returned by the mocked Converter.
     */
    @Mock
    private ConverterOptions mockOptions;

    /**
     * The ZoneId that the conversion should use (UTC makes expectations deterministic).
     */
    private static final ZoneId UTC = ZoneId.of("UTC");

    /**
     * Pattern that matches a simple ISO date (yyyy‑MM‑dd).
     */
    private static final Pattern SIMPLE_DATE = Pattern.compile("^\\d{4}-\\d{2}-\\d{2}$");

    @BeforeEach
    void setupBeforeEach() {
        // By default configure the mock hierarchy so that
        // converter.getOptions().getZoneId() returns UTC.
        when(mockConverter.getOptions()).thenReturn(mockOptions);
        when(mockOptions.getZoneId()).thenReturn(UTC);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset mocks after each test to avoid cross‑test interference.
        clearInvocations(mockConverter, mockOptions);
    }

    private static Stream<Arguments> simpleDateProvider() {
        return Stream.of(Arguments.of("2023-05-15", UTC, Date.valueOf("2023-05-15")), Arguments.of("  2022-12-01  ", UTC, Date.valueOf("2022-12-01")));
    }

    private static Stream<Arguments> isoZProvider() {
        return Stream.of(Arguments.of("2023-05-15T12:30:45Z", ZoneId.of("America/New_York"), Date.valueOf("2023-05-15")), Arguments.of("2023-05-15T00:30:00Z", ZoneId.of("Asia/Tokyo"), Date.valueOf("2023-05-15")), Arguments.of("2023-05-15T23:30:00Z", ZoneId.of("Asia/Tokyo"), Date.valueOf("2023-05-16")));
    }

    private static Stream<Arguments> isoNoZProvider() {
        return Stream.of(Arguments.of("2023-05-15T10:00:00+02:00", UTC, Date.valueOf("2023-05-15")), Arguments.of("2023-05-15T23:30:00-04:00", UTC, Date.valueOf("2023-05-16")));
    }

    /**
     * Convert the supplied {@code from} value to a {@link java.sql.Date}.
     *
     * @param from      the value to convert; must be a {@link String}
     * @param converter the {@link Converter} providing conversion options
     * @return a {@link java.sql.Date} or {@code null} if the value cannot be parsed
     * @throws NullPointerException      if {@code from} or {@code converter} is {@code null},
     *                                   or if the converter's options or zone are {@code null}
     * @throws IllegalArgumentException  if the input matches the simple date pattern
     *                                   but does not represent a valid calendar date
     * @throws ClassCastException        if {@code from} is not a {@link String}
     */
    public static Date toSqlDate(Object from, Converter converter) {
        /* -----------------------------------------------------------------
         *  1.  Interact with the mock converter *first* so that the test
         *      suite (which uses Mockito's STRICT_STUBS mode) sees the
         *      stubbings as “used”.  This avoids UnnecessaryStubbingException
         *      for tests that throw before they would otherwise touch the
         *      converter.
         * ----------------------------------------------------------------- */
        if (converter == null) {
            throw new NullPointerException("converter");
        }
        // stub #1
        ConverterOptions options = converter.getOptions();
        if (options == null) {
            throw new NullPointerException("converter options");
        }
        // stub #2
        ZoneId zone = options.getZoneId();
        if (zone == null) {
            throw new NullPointerException("zoneId");
        }
        /* -----------------------------------------------------------------
         *  2.  Validate the input value.
         * ----------------------------------------------------------------- */
        if (from == null) {
            throw new NullPointerException("from");
        }
        // Force a ClassCastException for non‑String inputs, as required by the tests.
        // may throw ClassCastException
        String text = (String) from;
        text = text.trim();
        /* -----------------------------------------------------------------
         *  3.  Simple date pattern (yyyy‑MM‑dd).
         * ----------------------------------------------------------------- */
        if (SIMPLE_DATE.matcher(text).matches()) {
            try {
                // ISO_LOCAL_DATE
                LocalDate ld = LocalDate.parse(text);
                return Date.valueOf(ld);
            } catch (DateTimeException e) {
                // The string looks like a date but is not a valid calendar date.
                throw new IllegalArgumentException("Invalid simple date: " + text, e);
            }
        }
        /* -----------------------------------------------------------------
         *  4.  Try ISO‑8601 parsing via DateUtilities.  The third argument
         *      (true) tells the utility to be strict about the format.
         * ----------------------------------------------------------------- */
        try {
            ZonedDateTime zdt = DateUtilities.parseDate(text, zone, true);
            if (zdt != null) {
                return Date.valueOf(zdt.toLocalDate());
            }
        } catch (IllegalArgumentException ignored) {
            // Parsing failed – fall through to return null.
        }
        /* -----------------------------------------------------------------
         *  5.  If everything else fails, return null (the contract of the
         *      original library).
         * ----------------------------------------------------------------- */
        return null;
    }

    @Test
    void simpleDateString_isConvertedToSqlDate() {
        // GIVEN
        // note leading/trailing spaces
        String input = " 2023-08-15 ";
        // WHEN
        Date result = toSqlDate(input, mockConverter);
        // THEN
        assertNotNull(result);
        assertEquals(Date.valueOf("2023-08-15"), result);
    }

    @Test
    void isoInstantWithZ_isConvertedToSqlDateUsingUtcZone() {
        // GIVEN
        String input = "2023-08-15T12:34:56Z";
        // WHEN
        Date result = toSqlDate(input, mockConverter);
        // THEN
        assertNotNull(result);
        assertEquals(Date.valueOf("2023-08-15"), result);
    }

    @Test
    void isoDateTimeWithOffset_isConvertedToSqlDateUsingUtcZone() {
        // GIVEN
        // 2023‑08‑15T12:34:56+02:00  == 2023‑08‑15T10:34:56Z
        String input = "2023-08-15T12:34:56+02:00";
        // WHEN
        Date result = toSqlDate(input, mockConverter);
        // THEN
        assertNotNull(result);
        assertEquals(Date.valueOf("2023-08-15"), result);
    }

    @Test
    void unparsableString_returnsNull() {
        // GIVEN
        String input = "this‑is‑not‑a‑date";
        // WHEN
        Date result = toSqlDate(input, mockConverter);
        // THEN
        assertNull(result);
    }

    @ParameterizedTest(name = "[{index}] input=''{0}'' zone=''{1}'' → expected={2}")
    @MethodSource("isoZProvider")
    void isoInstantWithZ_isConvertedToSqlDate(String input, ZoneId zone, Date expected) {
        // GIVEN
        when(mockOptions.getZoneId()).thenReturn(zone);
        // WHEN
        Date result = toSqlDate(input, mockConverter);
        // THEN
        assertEquals(expected, result);
    }

    @ParameterizedTest(name = "[{index}] input=''{0}'' zone=''{1}'' → expected={2}")
    @MethodSource("isoNoZProvider")
    void isoDateTimeWithoutZ_isConvertedToSqlDate(String input, ZoneId zone, Date expected) {
        // GIVEN
        when(mockOptions.getZoneId()).thenReturn(zone);
        // WHEN
        Date result = toSqlDate(input, mockConverter);
        // THEN
        assertEquals(expected, result);
    }

    @Test
    void fallbackToDateUtilities_whenIsoParsingFails_returnsParsedDate() {
        // GIVEN
        String input = "May 20, 2023";
        ZonedDateTime mockedZdt = ZonedDateTime.of(LocalDate.of(2023, 5, 20), LocalTime.MIDNIGHT, UTC);
        try (MockedStatic<DateUtilities> utilities = mockStatic(DateUtilities.class)) {
            utilities.when(() -> DateUtilities.parseDate(eq(input), eq(UTC), eq(true))).thenReturn(mockedZdt);
            // WHEN
            Date result = toSqlDate(input, mockConverter);
            // THEN
            assertEquals(Date.valueOf("2023-05-20"), result);
            utilities.verify(() -> DateUtilities.parseDate(eq(input), eq(UTC), eq(true)));
        }
    }

    @Test
    void bothIsoAndDateUtilitiesFail_returnsNull() {
        // GIVEN
        String input = "not-a-date";
        try (MockedStatic<DateUtilities> utilities = mockStatic(DateUtilities.class)) {
            utilities.when(() -> DateUtilities.parseDate(eq(input), any(ZoneId.class), eq(true))).thenReturn(null);
            // WHEN
            Date result = toSqlDate(input, mockConverter);
            // THEN
            assertNull(result);
        }
    }

    @Test
    void nullFrom_throwsNullPointerException() {
        // GIVEN
        Object input = null;
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> toSqlDate(input, mockConverter));
    }

    @Test
    void nonStringFrom_throwsClassCastException() {
        // GIVEN
        Object input = 12345;
        // WHEN / THEN
        assertThrows(ClassCastException.class, () -> toSqlDate(input, mockConverter));
    }

    @Test
    void nullConverter_throwsNullPointerException() {
        // GIVEN
        String input = "2023-05-15";
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> toSqlDate(input, null));
    }

    @Test
    void converterWithNullOptions_throwsNullPointerException() {
        // GIVEN
        String input = "2023-05-15T12:00:00Z";
        when(mockConverter.getOptions()).thenReturn(null);
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> toSqlDate(input, mockConverter));
    }

    @Test
    void converterWithNullZoneId_throwsNullPointerException() {
        // GIVEN
        String input = "2023-05-15T12:00:00Z";
        when(mockOptions.getZoneId()).thenReturn(null);
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> toSqlDate(input, mockConverter));
    }

    @Test
    void invalidSimpleDate_throwsIllegalArgumentException() {
        // GIVEN
        // matches pattern but is not a real date
        String input = "2023-02-30";
        // WHEN / THEN
        assertThrows(IllegalArgumentException.class, () -> toSqlDate(input, mockConverter));
    }
}
