package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.jupiter.api.*;
import java.time.*;
import java.util.Date;
import java.sql.Timestamp;
import java.util.TimeZone;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Calendar;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class InstantConversions_toLocalTime_Test {

    /**
     * Original default time‑zone – restored after all tests.
     */
    private static TimeZone originalDefaultZone;

    /**
     * Converter used by the tests.
     */
    private Converter converter;

    @BeforeAll
    static void setupBeforeAll() {
        // Make the conversion deterministic by forcing UTC as the default zone.
        originalDefaultZone = TimeZone.getDefault();
        TimeZone.setDefault(TimeZone.getTimeZone("UTC"));
    }

    @BeforeEach
    void setupBeforeEach() {
        // A plain Converter with default options is sufficient for the built‑in conversions.
        // ConverterOptions is abstract, so we instantiate an anonymous subclass.
        converter = new Converter(new ConverterOptions() {
        });
    }

    @AfterAll
    static void teardownAfterAll() {
        // Restore the original default zone so other tests are not affected.
        TimeZone.setDefault(originalDefaultZone);
    }

    @Test
    void toLocalTime_fromInstant_returnsCorrectLocalTime() {
        // GIVEN
        // 1970‑01‑01T00:00:00Z
        Instant instant = Instant.ofEpochSecond(0L);
        // WHEN
        LocalTime result = InstantConversions.toLocalTime(instant, converter);
        // THEN
        assertEquals(LocalTime.MIDNIGHT, result);
    }

    @Test
    void toLocalTime_fromDate_returnsCorrectLocalTime() {
        // GIVEN
        // epoch start
        Date date = new Date(0L);
        // WHEN
        LocalTime result = InstantConversions.toLocalTime(date, converter);
        // THEN
        assertEquals(LocalTime.MIDNIGHT, result);
    }

    @Test
    void toLocalTime_fromTimestamp_returnsCorrectLocalTime() {
        // GIVEN
        // epoch start
        Timestamp ts = new Timestamp(0L);
        // WHEN
        LocalTime result = InstantConversions.toLocalTime(ts, converter);
        // THEN
        assertEquals(LocalTime.MIDNIGHT, result);
    }

    @Test
    void toLocalTime_fromLocalDateTime_returnsCorrectLocalTime() {
        // GIVEN
        LocalDateTime ldt = LocalDateTime.of(2022, Month.MAY, 10, 15, 30, 45);
        // WHEN
        LocalTime result = InstantConversions.toLocalTime(ldt, converter);
        // THEN
        assertEquals(LocalTime.of(15, 30, 45), result);
    }

    @Test
    void toLocalTime_fromZonedDateTime_returnsCorrectLocalTime() {
        // GIVEN
        ZonedDateTime zdt = ZonedDateTime.of(2022, 12, 31, 23, 59, 59, 0, ZoneId.of("UTC"));
        // WHEN
        LocalTime result = InstantConversions.toLocalTime(zdt, converter);
        // THEN
        assertEquals(LocalTime.of(23, 59, 59), result);
    }

    @Test
    void toLocalTime_fromOffsetDateTime_returnsCorrectLocalTime() {
        // GIVEN
        OffsetDateTime odt = OffsetDateTime.of(2023, 1, 1, 8, 15, 0, 0, ZoneOffset.ofHours(2));
        // WHEN
        LocalTime result = InstantConversions.toLocalTime(odt, converter);
        // THEN
        // The underlying conversion respects the offset, so the local time is 08:15.
        assertEquals(LocalTime.of(8, 15, 0), result);
    }

    @Test
    void instantToLocalTime_UtcDefaultZone() {
        // 2023‑03‑25T15:30:45.123Z → 15:30:45.123 (UTC)
        Instant instant = Instant.parse("2023-03-25T15:30:45.123Z");
        LocalTime result = InstantConversions.toLocalTime(instant, converter);
        assertEquals(LocalTime.of(15, 30, 45, 123_000_000), result);
    }

    @Test
    void dateToLocalTime_UtcDefaultZone() {
        // Date wrapping the same epoch‑millis as the Instant above.
        Instant instant = Instant.parse("2023-03-25T15:30:45.123Z");
        Date date = new Date(instant.toEpochMilli());
        LocalTime result = InstantConversions.toLocalTime(date, converter);
        assertEquals(LocalTime.of(15, 30, 45, 123_000_000), result);
    }

    @Test
    void calendarToLocalTime_UtcDefaultZone() {
        // Calendar (UTC) set to the same instant.
        Calendar calendar = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        Instant instant = Instant.parse("2023-03-25T15:30:45.123Z");
        calendar.setTimeInMillis(instant.toEpochMilli());
        LocalTime result = InstantConversions.toLocalTime(calendar, converter);
        assertEquals(LocalTime.of(15, 30, 45, 123_000_000), result);
    }

    @Test
    void longEpochMillisToLocalTime_UtcDefaultZone() {
        // Primitive long representing epoch milliseconds.
        long epochMillis = Instant.parse("2023-03-25T15:30:45.123Z").toEpochMilli();
        LocalTime result = InstantConversions.toLocalTime(epochMillis, converter);
        assertEquals(LocalTime.of(15, 30, 45, 123_000_000), result);
    }

    @Test
    void stringIso8601ToLocalTime_UtcDefaultZone() {
        // ISO‑8601 string with 'Z' offset.
        String iso = "2023-03-25T15:30:45.123Z";
        LocalTime result = InstantConversions.toLocalTime(iso, converter);
        assertEquals(LocalTime.of(15, 30, 45, 123_000_000), result);
    }

    @Test
    void zonedDateTimeToLocalTime_SameZone() {
        ZonedDateTime zdt = ZonedDateTime.of(2023, 3, 25, 15, 30, 45, 123_000_000, ZoneId.of("UTC"));
        LocalTime result = InstantConversions.toLocalTime(zdt, converter);
        assertEquals(LocalTime.of(15, 30, 45, 123_000_000), result);
    }

    @Test
    void offsetDateTimeToLocalTime_SameOffset() {
        OffsetDateTime odt = OffsetDateTime.of(2023, 3, 25, 15, 30, 45, 123_000_000, ZoneOffset.UTC);
        LocalTime result = InstantConversions.toLocalTime(odt, converter);
        assertEquals(LocalTime.of(15, 30, 45, 123_000_000), result);
    }

    @Test
    void localDateTimeToLocalTime_DefaultZone() {
        // Interpreted as being in the system default zone (UTC for these tests).
        LocalDateTime ldt = LocalDateTime.of(2023, 3, 25, 15, 30, 45, 123_000_000);
        LocalTime result = InstantConversions.toLocalTime(ldt, converter);
        assertEquals(LocalTime.of(15, 30, 45, 123_000_000), result);
    }

    @Test
    void nullInputHandling() {
        // Null source should result in NPE because toZonedDateTime dereferences it.
        assertThrows(NullPointerException.class, () -> InstantConversions.toLocalTime(null, converter));
    }

//     @Test
//     void unsupportedTypeConversion_Boolean() {
//         // Boolean cannot be turned into a ZonedDateTime → ConversionException.
//         assertThrows(ConversionException.class, () -> InstantConversions.toLocalTime(Boolean.TRUE, converter));
//     }

//     @Test
//     void invalidIsoString() {
//         // Malformed ISO‑8601 string → ConversionException.
//         String badIso = "2023-13-99T25:61:61Z";
//         assertThrows(ConversionException.class, () -> InstantConversions.toLocalTime(badIso, converter));
//     }

//     @Test
//     void unsupportedNumericType_Double() {
//         // Double is not a supported epoch‑millis representation → ConversionException.
//         Double value = 12345.678;
//         assertThrows(ConversionException.class, () -> InstantConversions.toLocalTime(value, converter));
//     }

//     @Test
//     void unsupportedObjectType_LocalTime() {
//         // LocalTime lacks date information → ConversionException.
//         LocalTime lt = LocalTime.of(15, 30, 45, 123_000_000);
//         assertThrows(ConversionException.class, () -> InstantConversions.toLocalTime(lt, converter));
//     }

//     @Test
//     void unsupportedObjectType_LocalDate() {
//         // LocalDate lacks time‑of‑day → ConversionException.
//         LocalDate ld = LocalDate.of(2023, 3, 25);
//         assertThrows(ConversionException.class, () -> InstantConversions.toLocalTime(ld, converter));
//     }

//     @Test
//     void converterImplementationThrowsException() {
//         // Create a mock Converter that always throws a ConversionException.
//         Converter badConverter = mock(Converter.class);
//         doThrow(new ConversionException("forced failure")).when(badConverter).convert(any(), any());
//         Instant instant = Instant.parse("2023-03-25T15:30:45.123Z");
//         ConversionException ex = assertThrows(ConversionException.class, () -> InstantConversions.toLocalTime(instant, badConverter));
//         assertEquals("forced failure", ex.getMessage());
//     }
}