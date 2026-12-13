package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.util.Date;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.time.*;
import java.time.format.DateTimeParseException;
import java.util.stream.Stream;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class StringConversions_toDate_Test {

    private static Stream<Arguments> nullHandlingProvider() {
        // a dummy (non‑null) converter – the method does not use it
        Converter dummy = mock(Converter.class);
        return Stream.of(// case 1 – source is null
        Arguments.of(null, dummy, "When the source object is null, toZonedDateTime returns null, therefore toDate must return null."), // case 2 – source is an un‑parseable string
        Arguments.of("UNPARSEABLE_STRING", dummy, "A string that cannot be parsed to a ZonedDateTime causes toZonedDateTime to return null, so toDate must also return null."));
    }

    private static Stream<Arguments> isoStringProvider() {
        Converter dummy = mock(Converter.class);
        return Stream.of(Arguments.of("2023-03-25T12:34:56Z", dummy, "2023-03-25T12:34:56Z", "A well‑formed ISO‑8601 string ending with 'Z' should be parsed to a ZonedDateTime in UTC and then converted to a java.util.Date representing the same instant."));
    }

    @Test
    void toDate_givenNullSource_returnsNull() {
        // GIVEN
        Object source = null;
        // not used by the method
        Converter converter = null;
        // WHEN
        Date result = StringConversions.toDate(source, converter);
        // THEN
        assertNull(result, "Converting a null source should return null.");
    }

    @Test
    void toDate_givenZonedDateTime_returnsEquivalentDate() {
        // GIVEN
        ZonedDateTime zdt = ZonedDateTime.of(2023, 5, 15, 10, 30, 45, 123_000_000, ZoneOffset.UTC);
        // not used by the method
        Converter converter = null;
        // WHEN
        Date result = StringConversions.toDate(zdt, converter);
        // THEN
        assertNotNull(result, "Resulting Date should not be null.");
        assertEquals(Date.from(zdt.toInstant()), result, "The Date should represent the same instant as the source ZonedDateTime.");
    }

    @Test
    void toDate_givenIsoString_returnsParsedDate() {
        // GIVEN
        // ISO‑8601 instant string (UTC)
        String isoString = "2022-12-31T23:59:59Z";
        // Expected instant
        Instant expectedInstant = Instant.parse(isoString);
        // not used by the method
        Converter converter = null;
        // WHEN
        Date result = StringConversions.toDate(isoString, converter);
        // THEN
        assertNotNull(result, "Resulting Date should not be null.");
        assertEquals(Date.from(expectedInstant), result, "The Date should correspond to the instant represented by the ISO‑8601 string.");
    }

    @Test
    void toDate_givenInvalidString_throwsDateTimeParseException() {
        // GIVEN
        String badString = "not-a-date";
        // not used by the method
        Converter converter = null;
        // WHEN / THEN
        assertThrows(DateTimeParseException.class, () -> StringConversions.toDate(badString, converter), "An invalid date string should cause a DateTimeParseException.");
    }

    /**
     * Group: toDate - null handling (null source or un‑parseable string).
     */
    @ParameterizedTest(name = "[{index}] from={0}")
    @MethodSource("nullHandlingProvider")
    void toDate_nullHandling(Object from, Converter converter, String description) {
        // WHEN
        Date result = StringConversions.toDate(from, converter);
        // THEN
        assertNull(result, description);
    }

    /**
     * Group: toDate - ISO8601 string with UTC zone.
     */
    @ParameterizedTest(name = "[{index}] isoString={0}")
    @MethodSource("isoStringProvider")
    void toDate_isoString(String isoString, Converter converter, String expectedIso, String description) {
        // GIVEN
        Instant expectedInstant = Instant.parse(expectedIso);
        // WHEN
        Date result = StringConversions.toDate(isoString, converter);
        // THEN
        assertNotNull(result, description);
        assertEquals(Date.from(expectedInstant), result, "The Date should correspond to the instant represented by the ISO‑8601 string.");
    }

    /**
     * Group: toDate - null converter.
     */
    @Test
    void toDate_nullConverter_throwsNullPointerException() {
        // GIVEN
        String isoString = "2023-03-25T12:34:56Z";
        // deliberately null
        Converter nullConverter = null;
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> StringConversions.toDate(isoString, nullConverter), "Passing a null Converter should cause a NullPointerException because the method expects a non‑null converter.");
    }

    /**
     * Group: toDate - out‑of‑range ZonedDateTime.
     */
    @Test
    void toDate_outOfRangeZonedDateTime_throwsDateTimeException() {
        // GIVEN
        // Construct a ZonedDateTime far beyond the epoch‑millis range supported by java.util.Date
        ZonedDateTime farFuture = ZonedDateTime.of(// year 999,999,999
        Year.of(999_999_999).getValue(), 12, 31, 23, 59, 59, 0, ZoneOffset.UTC);
        Converter dummy = mock(Converter.class);
        // WHEN / THEN
        assertThrows(DateTimeException.class, () -> StringConversions.toDate(farFuture, dummy), "A ZonedDateTime whose instant is far beyond the range supported by java.util.Date should cause Date.from(zdt.toInstant()) to throw DateTimeException.");
    }
}
