package com.cedarsoftware.util.convert;

import java.time.*;
import java.time.format.DateTimeParseException;
import java.sql.Timestamp;
import java.util.Map;
import java.util.Date;
import java.util.Calendar;
import java.util.HashMap;
import java.util.GregorianCalendar;
import java.util.stream.Stream;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.mockito.ArgumentMatchers.any;

/**
 * Tests for {@link LocalDateTimeConversions#toLocalDate(Object, Converter)}.
 */
@ExtendWith(MockitoExtension.class)
class LocalDateTimeConversions_toLocalDate_Test {

    /**
     * Mocked static scope for {@link LocalDateTimeConversions}.
     */
    private MockedStatic<LocalDateTimeConversions> staticMock;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh static mock for each test to avoid cross‑test interference.
        staticMock = mockStatic(LocalDateTimeConversions.class);
    }

    @AfterEach
    void teardownAfterEach() {
        // Release the static mock – this also verifies that no unexpected interactions occurred.
        staticMock.close();
    }

    /* --------------------------------------------------------------
     *  Helper – make the static call delegate to the real implementation
     * -------------------------------------------------------------- */
    private void delegateToRealZonedDateTime() {
        // For any arguments, call the actual method implementation.
        staticMock.when(() -> LocalDateTimeConversions.toZonedDateTime(any(), any()))
                  .thenAnswer(invocation -> {
                      Object from = invocation.getArgument(0);
                      Converter conv = invocation.getArgument(1);
                      // Call the real method (outside the mock). The real method is
                      // package‑private, but we are in the same package, so we can invoke it directly.
                      return LocalDateTimeConversions.toZonedDateTime(from, conv);
                  });
    }

    private static Stream<Arguments> isoDateStringProvider() {
        return Stream.of(
                Arguments.of("2023-05-17", LocalDate.of(2023, 5, 17)),
                Arguments.of("2023-05-17T14:30:00Z", LocalDate.of(2023, 5, 17))
        );
    }

    /* --------------------------------------------------------------
     *  1. Direct LocalDate (already covered in the original framework)
     * -------------------------------------------------------------- */
    @Test
    void toLocalDate_DirectLocalDate_ReturnsSameInstance() {
        LocalDate expected = LocalDate.of(2023, 5, 17);
        delegateToRealZonedDateTime();
        LocalDate actual = LocalDateTimeConversions.toLocalDate(expected, null);
        assertEquals(expected, actual, "When the source is already a LocalDate the same instance should be returned.");
    }

    /* --------------------------------------------------------------
     *  2. LocalDateTime → LocalDate
     * -------------------------------------------------------------- */
    @Test
    void toLocalDate_FromLocalDateTime_ExtractsDate() {
        LocalDateTime ldt = LocalDateTime.of(2023, 5, 17, 14, 30, 0);
        delegateToRealZonedDateTime();
        LocalDate result = LocalDateTimeConversions.toLocalDate(ldt, null);
        assertEquals(LocalDate.of(2023, 5, 17), result);
    }

    /* --------------------------------------------------------------
     *  3. ZonedDateTime → LocalDate (UTC zone)
     * -------------------------------------------------------------- */
    @Test
    void toLocalDate_FromZonedDateTime_RespectsZone() {
        ZonedDateTime zdt = ZonedDateTime.of(2023, 5, 17, 23, 45, 0, 0, ZoneId.of("UTC"));
        delegateToRealZonedDateTime();
        LocalDate result = LocalDateTimeConversions.toLocalDate(zdt, null);
        assertEquals(LocalDate.of(2023, 5, 17), result);
    }

    /* --------------------------------------------------------------
     *  4. java.util.Date (treated as UTC epoch‑millis)
     * -------------------------------------------------------------- */
    @Test
    void toLocalDate_FromUtilDate_UtcInterpretation() {
        Date date = Date.from(Instant.parse("2023-05-17T12:00:00Z"));
        delegateToRealZonedDateTime();
        LocalDate result = LocalDateTimeConversions.toLocalDate(date, null);
        assertEquals(LocalDate.of(2023, 5, 17), result);
    }

    /* --------------------------------------------------------------
     *  5. java.sql.Timestamp
     * -------------------------------------------------------------- */
    @Test
    void toLocalDate_FromTimestamp_ReturnsDatePart() {
        Timestamp ts = Timestamp.valueOf("2023-05-17 08:15:30");
        delegateToRealZonedDateTime();
        LocalDate result = LocalDateTimeConversions.toLocalDate(ts, null);
        assertEquals(LocalDate.of(2023, 5, 17), result);
    }

    /* --------------------------------------------------------------
     *  6. Calendar (UTC)
     * -------------------------------------------------------------- */
    @Test
    void toLocalDate_FromCalendar_UtcZone() {
        Calendar cal = GregorianCalendar.from(ZonedDateTime.of(2023, 5, 17, 0, 0, 0, 0, ZoneOffset.UTC));
        delegateToRealZonedDateTime();
        LocalDate result = LocalDateTimeConversions.toLocalDate(cal, null);
        assertEquals(LocalDate.of(2023, 5, 17), result);
    }

    /* --------------------------------------------------------------
     *  7. Epoch milliseconds (Long)
     * -------------------------------------------------------------- */
    @Test
    void toLocalDate_FromLongEpochMillis() {
        Long epochMillis = Instant.parse("2023-05-17T00:00:00Z").toEpochMilli();
        delegateToRealZonedDateTime();
        LocalDate result = LocalDateTimeConversions.toLocalDate(epochMillis, null);
        assertEquals(LocalDate.of(2023, 5, 17), result);
    }

    /* --------------------------------------------------------------
     *  8. ISO‑8601 date string
     * -------------------------------------------------------------- */
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("isoDateStringProvider")
    void toLocalDate_FromIsoString(String input, LocalDate expected) {
        delegateToRealZonedDateTime();
        LocalDate result = LocalDateTimeConversions.toLocalDate(input, null);
        assertEquals(expected, result);
    }

    /* --------------------------------------------------------------
     *  9. Custom formatted string using a mock Converter
     * -------------------------------------------------------------- */
    @Test
    void toLocalDate_CustomFormatter_WithMockConverter() {
        String source = "17/05/2023";
        Converter mockConverter = mock(Converter.class);
        ZonedDateTime expectedZdt = ZonedDateTime.of(2023, 5, 17, 0, 0, 0, 0, ZoneOffset.UTC);
        staticMock.when(() -> LocalDateTimeConversions.toZonedDateTime(source, mockConverter))
                  .thenReturn(expectedZdt);
        LocalDate result = LocalDateTimeConversions.toLocalDate(source, mockConverter);
        assertEquals(LocalDate.of(2023, 5, 17), result);
        staticMock.verify(() -> LocalDateTimeConversions.toZonedDateTime(source, mockConverter), times(1));
    }

    /* --------------------------------------------------------------
     * 10. Unsupported source type – Object
     * -------------------------------------------------------------- */
    @Test
    void toLocalDate_UnsupportedObject_ThrowsIllegalArgumentException() {
        Object unsupported = new Object();
        delegateToRealZonedDateTime();
        assertThrows(IllegalArgumentException.class,
                () -> LocalDateTimeConversions.toLocalDate(unsupported, null));
    }

    /* --------------------------------------------------------------
     * 11. Null source → null result
     * -------------------------------------------------------------- */
    @Test
    void toLocalDate_NullSource_ReturnsNull() {
        delegateToRealZonedDateTime();
        assertNull(LocalDateTimeConversions.toLocalDate(null, null));
    }

    /* --------------------------------------------------------------
     * 12. OffsetDateTime with negative offset
     * -------------------------------------------------------------- */
    @Test
    void toLocalDate_FromOffsetDateTime_NegativeOffset() {
        OffsetDateTime odt = OffsetDateTime.of(2023, 5, 17, 23, 30, 0, 0, ZoneOffset.ofHours(-5));
        delegateToRealZonedDateTime();
        LocalDate result = LocalDateTimeConversions.toLocalDate(odt, null);
        // 2023‑05‑18 in UTC after applying the offset.
        assertEquals(LocalDate.of(2023, 5, 18), result);
    }

    /* --------------------------------------------------------------
     * 13. Instant
     * -------------------------------------------------------------- */
    @Test
    void toLocalDate_FromInstant() {
        Instant instant = Instant.parse("2023-05-17T23:00:00Z");
        delegateToRealZonedDateTime();
        LocalDate result = LocalDateTimeConversions.toLocalDate(instant, null);
        assertEquals(LocalDate.of(2023, 5, 17), result);
    }

    /* --------------------------------------------------------------
     * 14. java.sql.Date
     * -------------------------------------------------------------- */
    @Test
    void toLocalDate_FromSqlDate() {
        java.sql.Date sqlDate = java.sql.Date.valueOf("2023-05-17");
        delegateToRealZonedDateTime();
        LocalDate result = LocalDateTimeConversions.toLocalDate(sqlDate, null);
        assertEquals(LocalDate.of(2023, 5, 17), result);
    }

    /* --------------------------------------------------------------
     * 15. Calendar with non‑UTC zone (America/New_York)
     * -------------------------------------------------------------- */
    @Test
    void toLocalDate_FromCalendar_NonUtcZone() {
        Calendar cal = GregorianCalendar.from(
                ZonedDateTime.of(2023, 5, 17, 22, 0, 0, 0, ZoneId.of("America/New_York")));
        delegateToRealZonedDateTime();
        LocalDate result = LocalDateTimeConversions.toLocalDate(cal, null);
        // 22:00‑05:00 => 03:00 UTC on the next day.
        assertEquals(LocalDate.of(2023, 5, 18), result);
    }

    /* --------------------------------------------------------------
     * 16. Epoch seconds as Integer
     * -------------------------------------------------------------- */
    @Test
    void toLocalDate_FromIntegerEpochSeconds() {
        Integer epochSeconds = (int) Instant.parse("2023-05-17T00:00:00Z").getEpochSecond();
        delegateToRealZonedDateTime();
        LocalDate result = LocalDateTimeConversions.toLocalDate(epochSeconds, null);
        assertEquals(LocalDate.of(2023, 5, 17), result);
    }

    /* --------------------------------------------------------------
     * 17. Negative epoch milliseconds (pre‑1970)
     * -------------------------------------------------------------- */
    @Test
    void toLocalDate_NegativeEpochMillis_Pre1970() {
        Long epochMillis = Instant.parse("1969-12-31T23:00:00Z").toEpochMilli();
        delegateToRealZonedDateTime();
        LocalDate result = LocalDateTimeConversions.toLocalDate(epochMillis, null);
        assertEquals(LocalDate.of(1969, 12, 31), result);
    }

    /* --------------------------------------------------------------
     * 18. Malformed ISO‑8601 string → DateTimeParseException
     * -------------------------------------------------------------- */
    @Test
    void toLocalDate_MalformedIsoString_ThrowsDateTimeParseException() {
        String bad = "2023/05/17";
        delegateToRealZonedDateTime();
        assertThrows(DateTimeParseException.class,
                () -> LocalDateTimeConversions.toLocalDate(bad, null));
    }

    /* --------------------------------------------------------------
     * 19. Converter throws during parsing
     * -------------------------------------------------------------- */
    @Test
    void toLocalDate_ConverterThrows_PropagatesRuntimeException() {
        String source = "17‑05‑2023";
        Converter mockConverter = mock(Converter.class);
        staticMock.when(() -> LocalDateTimeConversions.toZonedDateTime(source, mockConverter))
                  .thenThrow(new RuntimeException("parse error"));
        RuntimeException ex = assertThrows(RuntimeException.class,
                () -> LocalDateTimeConversions.toLocalDate(source, mockConverter));
        assertEquals("parse error", ex.getMessage());
    }

    /* --------------------------------------------------------------
     * 20. Unsupported numeric type Float → IllegalArgumentException
     * -------------------------------------------------------------- */
    @Test
    void toLocalDate_UnsupportedFloat_ThrowsIllegalArgumentException() {
        Float f = Float.valueOf(1.23f);
        delegateToRealZonedDateTime();
        assertThrows(IllegalArgumentException.class,
                () -> LocalDateTimeConversions.toLocalDate(f, null));
    }

    /* --------------------------------------------------------------
     * 21. Empty/whitespace string → DateTimeParseException
     * -------------------------------------------------------------- */
    @Test
    void toLocalDate_EmptyString_ThrowsDateTimeParseException() {
        String empty = "   ";
        delegateToRealZonedDateTime();
        assertThrows(DateTimeParseException.class,
                () -> LocalDateTimeConversions.toLocalDate(empty, null));
    }

    /* --------------------------------------------------------------
     * 22. Unsupported numeric type Double → IllegalArgumentException
     * -------------------------------------------------------------- */
    @Test
    void toLocalDate_UnsupportedDouble_ThrowsIllegalArgumentException() {
        Double d = Double.valueOf(1.23);
        delegateToRealZonedDateTime();
        assertThrows(IllegalArgumentException.class,
                () -> LocalDateTimeConversions.toLocalDate(d, null));
    }

    /* --------------------------------------------------------------
     * 23. Unsupported source type LocalTime → IllegalArgumentException
     * -------------------------------------------------------------- */
    @Test
    void toLocalDate_UnsupportedLocalTime_ThrowsIllegalArgumentException() {
        LocalTime lt = LocalTime.of(14, 30);
        delegateToRealZonedDateTime();
        assertThrows(IllegalArgumentException.class,
                () -> LocalDateTimeConversions.toLocalDate(lt, null));
    }

    /* --------------------------------------------------------------
     * 24. Unsupported source type OffsetTime → IllegalArgumentException
     * -------------------------------------------------------------- */
    @Test
    void toLocalDate_UnsupportedOffsetTime_ThrowsIllegalArgumentException() {
        OffsetTime ot = OffsetTime.of(14, 30, 0, 0, ZoneOffset.ofHours(2));
        delegateToRealZonedDateTime();
        assertThrows(IllegalArgumentException.class,
                () -> LocalDateTimeConversions.toLocalDate(ot, null));
    }

    /* --------------------------------------------------------------
     * 25. Unsupported source type Map → IllegalArgumentException
     * -------------------------------------------------------------- */
    @Test
    void toLocalDate_UnsupportedMap_ThrowsIllegalArgumentException() {
        Map<String, String> map = new HashMap<>();
        delegateToRealZonedDateTime();
        assertThrows(IllegalArgumentException.class,
                () -> LocalDateTimeConversions.toLocalDate(map, null));
    }

    /* --------------------------------------------------------------
     * 26. Non‑ISO string without a Converter → DateTimeParseException
     * -------------------------------------------------------------- */
    @Test
    void toLocalDate_NonIsoStringWithoutConverter_ThrowsDateTimeParseException() {
        String source = "17/05/2023";
        delegateToRealZonedDateTime();
        assertThrows(DateTimeParseException.class,
                () -> LocalDateTimeConversions.toLocalDate(source, null));
    }

    /* --------------------------------------------------------------
     * 27. ISO string with impossible date → DateTimeParseException
     * -------------------------------------------------------------- */
    @Test
    void toLocalDate_ImpossibleIsoDate_ThrowsDateTimeParseException() {
        String source = "2023-02-30";
        delegateToRealZonedDateTime();
        assertThrows(DateTimeParseException.class,
                () -> LocalDateTimeConversions.toLocalDate(source, null));
    }

    /* --------------------------------------------------------------
     * 28. ISO string with invalid time component → DateTimeParseException
     * -------------------------------------------------------------- */
    @Test
    void toLocalDate_InvalidTimeComponent_ThrowsDateTimeParseException() {
        String source = "2023-05-17T24:01:00Z";
        delegateToRealZonedDateTime();
        assertThrows(DateTimeParseException.class,
                () -> LocalDateTimeConversions.toLocalDate(source, null));
    }

    /* --------------------------------------------------------------
     *  Additional direct tests for the static delegation behavior
     * -------------------------------------------------------------- */
    @Test
    void toLocalDate_DelegatesToToZonedDateTime_AndReturnsLocalDate() {
        Object source = "any‑value";
        Converter converter = mock(Converter.class);
        ZonedDateTime zoned = ZonedDateTime.of(2021, 7, 14, 12, 30, 0, 0, ZoneOffset.UTC);
        staticMock.when(() -> LocalDateTimeConversions.toZonedDateTime(source, converter))
                  .thenReturn(zoned);
        LocalDate result = LocalDateTimeConversions.toLocalDate(source, converter);
        assertEquals(LocalDate.of(2021, 7, 14), result,
                "The LocalDate should be extracted from the ZonedDateTime returned by the delegated method.");
        staticMock.verify(() -> LocalDateTimeConversions.toZonedDateTime(source, converter), times(1));
    }

    @Test
    void toLocalDate_WhenZonedDateTimeIsNull_ThrowsNullPointerException() {
        Object source = new Object();
        Converter converter = mock(Converter.class);
        staticMock.when(() -> LocalDateTimeConversions.toZonedDateTime(source, converter))
                  .thenReturn(null);
        assertThrows(NullPointerException.class,
                () -> LocalDateTimeConversions.toLocalDate(source, converter),
                "Calling toLocalDate when the delegated toZonedDateTime returns null should throw NPE.");
    }

    @Test
    void toLocalDate_WithRealConverterAndLocalDateInput_ReturnsSameDate() {
        LocalDate expected = LocalDate.of(2022, 12, 25);
        ConverterOptions options = mock(ConverterOptions.class);
        Converter converter = new Converter(options);
        LocalDate actual = LocalDateTimeConversions.toLocalDate(expected, converter);
        assertEquals(expected, actual,
                "When the source is already a LocalDate, the conversion should return the same instance.");
    }
}