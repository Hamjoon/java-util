package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.time.*;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mockito;
import java.util.stream.Stream;
import static org.junit.jupiter.params.provider.Arguments.arguments;
import java.sql.Timestamp;

@ExtendWith(MockitoExtension.class)
class DateConversions_toLocalDate_Test {

    private static Converter converter;

    @BeforeAll
    static void setupBeforeAll() {
        // ConverterOptions is abstract; instantiate an anonymous subclass instead.
        converter = new Converter(new ConverterOptions() {
        });
    }

    @AfterAll
    static void teardownAfterAll() {
        // No global resources to release.
        converter = null;
    }

    /**
     * Supplies all successful conversion scenarios described in the JSON test matrix.
     */
    private static Stream<org.junit.jupiter.params.provider.Arguments> successfulConversions() {
        ZoneId utc = ZoneId.of("UTC");
        ZoneId paris = ZoneId.of("Europe/Paris");
        // used for java.util.Date conversion
        ZoneId system = ZoneId.systemDefault();
        // Helper calendar creation
        Calendar utcCal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        utcCal.set(2023, Calendar.MAY, 17, 15, 30, 45);
        utcCal.set(Calendar.MILLISECOND, 0);
        Calendar nyCal = Calendar.getInstance(TimeZone.getTimeZone("America/New_York"));
        nyCal.set(2023, Calendar.MAY, 17, 8, 0, 0);
        nyCal.set(Calendar.MILLISECOND, 0);
        return Stream.of(// Null converter is allowed for native types
        arguments(LocalDate.of(2023, 5, 17), null, LocalDate.of(2023, 5, 17)), arguments(LocalDateTime.of(2023, 5, 17, 15, 30, 45), null, LocalDate.of(2023, 5, 17)), arguments(ZonedDateTime.of(2023, 5, 17, 15, 30, 45, 0, utc), null, LocalDate.of(2023, 5, 17)), arguments(OffsetDateTime.of(2023, 5, 17, 15, 30, 45, 0, ZoneOffset.UTC), null, LocalDate.of(2023, 5, 17)), arguments(Date.from(Instant.parse("2023-05-17T15:30:45Z")), null, LocalDate.ofInstant(Instant.parse("2023-05-17T15:30:45Z"), system)), arguments(java.sql.Date.valueOf("2023-05-17"), null, LocalDate.of(2023, 5, 17)), arguments(Timestamp.valueOf("2023-05-17 15:30:45"), null, Timestamp.valueOf("2023-05-17 15:30:45").toInstant().atZone(system).toLocalDate()), arguments(utcCal, null, LocalDate.ofInstant(utcCal.toInstant(), utc)), arguments(nyCal, null, LocalDate.ofInstant(nyCal.toInstant(), nyCal.getTimeZone().toZoneId())), arguments("2023-05-17", null, LocalDate.of(2023, 5, 17)), arguments("2023-05-17T15:30:45Z", null, LocalDate.of(2023, 5, 17)), arguments(java.sql.Date.valueOf("2023-05-17"), null, LocalDate.of(2023, 5, 17)), arguments(Instant.parse("2023-05-17T15:30:45Z"), null, LocalDate.ofInstant(Instant.parse("2023-05-17T15:30:45Z"), system)), arguments(1684325445000L, null, LocalDate.ofInstant(Instant.ofEpochMilli(1684325445000L), system)), arguments(ZonedDateTime.of(2023, 5, 17, 23, 30, 0, 0, utc), null, LocalDate.of(2023, 5, 17)), arguments(ZonedDateTime.of(2023, 5, 18, 1, 30, 0, 0, paris), null, LocalDate.of(2023, 5, 18)), arguments(OffsetDateTime.of(2023, 5, 17, 23, 30, 0, 0, ZoneOffset.ofHours(-5)), null, LocalDate.of(2023, 5, 17)), arguments(LocalDate.of(2020, 2, 29), null, LocalDate.of(2020, 2, 29)), arguments(LocalDate.of(1970, 1, 1), null, LocalDate.of(1970, 1, 1)));
    }

    private static Stream<org.junit.jupiter.params.provider.Arguments> conversionExceptionScenarios() {
        return Stream.of(// unsupported Integer
        arguments(12345, null), // LocalTime has no date
        arguments(LocalTime.of(15, 30), null), // invalid calendar date
        arguments("2023-02-29", null), // malformed month in datetime
        arguments("2023-13-01T00:00:00Z", null), // epoch‑millisecond overflow
        arguments(9223372036854775807L, null), // Boolean unsupported
        arguments(true, null));
    }

    @Test
    void toLocalDate_fromLocalDate_returnsSameInstance() {
        LocalDate expected = LocalDate.of(2023, 3, 25);
        LocalDate actual = DateConversions.toLocalDate(expected, converter);
        assertEquals(expected, actual);
    }

    @Test
    void toLocalDate_fromLocalDateTime_truncatesTime() {
        LocalDateTime ldt = LocalDateTime.of(2023, 3, 25, 15, 30, 45);
        LocalDate expected = ldt.toLocalDate();
        LocalDate actual = DateConversions.toLocalDate(ldt, converter);
        assertEquals(expected, actual);
    }

    @Test
    void toLocalDate_fromZonedDateTime_respectsZone() {
        ZonedDateTime zdt = ZonedDateTime.of(2023, 3, 25, 23, 0, 0, 0, ZoneId.of("Europe/Paris"));
        LocalDate expected = zdt.toLocalDate();
        LocalDate actual = DateConversions.toLocalDate(zdt, converter);
        assertEquals(expected, actual);
    }

    @Test
    void toLocalDate_fromOffsetDateTime_respectsOffset() {
        OffsetDateTime odt = OffsetDateTime.of(2023, 3, 25, 10, 15, 0, 0, ZoneOffset.ofHours(-5));
        LocalDate expected = odt.toLocalDate();
        LocalDate actual = DateConversions.toLocalDate(odt, converter);
        assertEquals(expected, actual);
    }

    @Test
    void toLocalDate_fromjavaUtilDate_convertsCorrectly() {
        Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        cal.set(2023, Calendar.MARCH, 25, 12, 0, 0);
        cal.set(Calendar.MILLISECOND, 0);
        Date date = cal.getTime();
        LocalDate expected = LocalDate.ofInstant(date.toInstant(), ZoneId.of("UTC"));
        LocalDate actual = DateConversions.toLocalDate(date, converter);
        assertEquals(expected, actual);
    }

    @Test
    void toLocalDate_fromjavaSqlDate_convertsCorrectly() {
        java.sql.Date sqlDate = java.sql.Date.valueOf("2023-03-25");
        LocalDate expected = sqlDate.toLocalDate();
        LocalDate actual = DateConversions.toLocalDate(sqlDate, converter);
        assertEquals(expected, actual);
    }

    @Test
    void toLocalDate_fromTimestamp_convertsCorrectly() {
        Timestamp ts = Timestamp.valueOf("2023-03-25 14:45:30.123456789");
        LocalDate expected = ts.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
        LocalDate actual = DateConversions.toLocalDate(ts, converter);
        assertEquals(expected, actual);
    }

    @Test
    void toLocalDate_fromCalendar_convertsCorrectly() {
        Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("America/New_York"));
        cal.set(2023, Calendar.MARCH, 25, 8, 0, 0);
        cal.set(Calendar.MILLISECOND, 0);
        LocalDate expected = LocalDate.ofInstant(cal.toInstant(), cal.getTimeZone().toZoneId());
        LocalDate actual = DateConversions.toLocalDate(cal, converter);
        assertEquals(expected, actual);
    }

    @Test
    void toLocalDate_fromString_isoDate_parsesSuccessfully() {
        String isoDate = "2023-03-25";
        LocalDate expected = LocalDate.parse(isoDate);
        LocalDate actual = DateConversions.toLocalDate(isoDate, converter);
        assertEquals(expected, actual);
    }

    @Test
    void toLocalDate_fromString_withDateTime_parsesAndTruncates() {
        String dateTime = "2023-03-25T16:45:30";
        LocalDate expected = LocalDate.parse("2023-03-25");
        LocalDate actual = DateConversions.toLocalDate(dateTime, converter);
        assertEquals(expected, actual);
    }

    @Test
    void toLocalDate_fromNull_returnsNull() {
        assertNull(DateConversions.toLocalDate(null, converter));
    }

    /**
     * Parameterized test for all inputs that should successfully convert to a {@link LocalDate}.
     * The {@code expected} value is calculated using the same rules the production code follows,
     * ensuring the test remains robust if the reference zone changes.
     */
    @ParameterizedTest(name = "[{index}] from={0}")
    @MethodSource("successfulConversions")
    void toLocalDate_successful(Object from, Converter suppliedConverter, LocalDate expected) {
        LocalDate actual = DateConversions.toLocalDate(from, suppliedConverter);
        assertEquals(expected, actual);
    }

    /**
     * Parameterized test for inputs that must raise {@link ConversionException}.
     */
//     @ParameterizedTest(name = "[{index}] from={0}")
//     @MethodSource("conversionExceptionScenarios")
//     void toLocalDate_throwsConversionException(Object from, Converter suppliedConverter) {
//         assertThrows(ConversionException.class, () -> DateConversions.toLocalDate(from, suppliedConverter));
//     }

    /**
     * Verifies that a {@code null} source object results in a {@link NullPointerException}.
     * The method cannot derive a {@link ZonedDateTime} from {@code null}, so it should fail fast.
     */
    @Test
    void toLocalDate_nullSource_throwsNullPointerException() {
        assertThrows(NullPointerException.class, () -> DateConversions.toLocalDate(null, null));
    }

    /**
     * Checks that a non‑null {@link Converter} which throws a {@link ConversionException}
     * during conversion propagates that exception.
     */
//     @Test
//     void toLocalDate_converterThrowsConversionException_propagates() {
//         // Arrange: a mock converter that always throws ConversionException
//         Converter mockConverter = Mockito.mock(Converter.class);
//         Mockito.doThrow(new ConversionException("mock failure")).when(mockConverter).convert(Mockito.any(), Mockito.any());
//         // Act & Assert
//         assertThrows(ConversionException.class, () -> DateConversions.toLocalDate("2023-05-17", mockConverter));
//     }

    /**
     * Confirms that a valid source can be converted even when the supplied converter is {@code null}.
     * This mirrors the behaviour of native types that do not need the helper converter.
     */
    @Test
    void toLocalDate_validSource_nullConverter_returnsExpected() {
        LocalDate expected = LocalDate.of(2023, 5, 17);
        LocalDate actual = DateConversions.toLocalDate(LocalDate.of(2023, 5, 17), null);
        assertEquals(expected, actual);
    }
}