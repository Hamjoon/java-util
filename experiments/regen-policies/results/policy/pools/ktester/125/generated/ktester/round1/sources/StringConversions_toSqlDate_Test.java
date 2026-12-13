package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import java.time.*;
import java.time.format.DateTimeParseException;
import java.util.*;
import java.util.stream.Stream;
import java.sql.Timestamp;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class StringConversions_toSqlDate_Test {

    /**
     * Shared {@link Converter} instance used by all tests.
     */
    private static Converter converter;

    @BeforeAll
    static void setupBeforeAll() {
        // Converter requires a ConverterOptions instance; the default constructor provides sensible defaults.
        // ConverterOptions is abstract, so we instantiate an anonymous subclass.
        converter = new Converter(new ConverterOptions() {
        });
    }

    @AfterAll
    static void teardownAfterAll() {
        // Release the shared Converter reference.
        converter = null;
    }

    /**
     * Helper that creates a {@link Date} from epoch milliseconds for assertions.
     */
    private static Date dateOf(long epochMilli) {
        return new Date(epochMilli);
    }

    static Stream<Arguments> validInstantConversionProvider() {
        return Stream.of(Arguments.of("Instant.ofEpochMilli(1_600_000_000_000L) → same epoch", Instant.ofEpochMilli(1_600_000_000_000L), dateOf(1_600_000_000_000L)), Arguments.of("java.util.Date(1_600_000_000_000L) → same epoch", new Date(1_600_000_000_000L), dateOf(1_600_000_000_000L)), Arguments.of("ISO‑8601 UTC string \"2020-09-13T12:34:56Z\" → epoch 1_600_004_096_000", "2020-09-13T12:34:56Z", dateOf(1_600_004_096_000L)));
    }

    @Test
    void toSqlDate_NullInput_ReturnsNull() {
        // GIVEN
        Object source = null;
        // WHEN
        Date result = StringConversions.toSqlDate(source, converter);
        // THEN
        assertNull(result, "Converting a null source should return null");
    }

    @Test
    void toSqlDate_DateInput_ReturnsEqualDate() {
        // GIVEN
        // java.util.Date
        Date now = new Date();
        // WHEN
        Date result = StringConversions.toSqlDate(now, converter);
        // THEN
        assertNotNull(result, "Result should not be null for a non‑null source");
        assertEquals(now.getTime(), result.getTime(), "The returned Date should have the same epoch milliseconds as the input Date");
    }

    @Test
    void toSqlDate_InstantInput_ReturnsDateWithSameInstant() {
        // GIVEN
        Instant instant = Instant.now();
        // WHEN
        Date result = StringConversions.toSqlDate(instant, converter);
        // THEN
        assertNotNull(result, "Result should not be null for a non‑null source");
        assertEquals(instant.toEpochMilli(), result.getTime(), "The returned Date should represent the same instant as the input Instant");
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("validInstantConversionProvider")
    void toSqlDate_ValidInstantConversions(String description, Object input, Date expected) {
        Date result = StringConversions.toSqlDate(input, converter);
        assertNotNull(result, description);
        assertEquals(expected.getTime(), result.getTime(), description);
    }

    @Test
    void toSqlDate_UnsupportedInteger_ReturnsNull() {
        // Integer cannot be turned into an Instant by the default Converter.
        Integer source = 12345;
        Date result = StringConversions.toSqlDate(source, converter);
        assertNull(result, "Unsupported source type should yield null");
    }

//     @Test
//     void toSqlDate_CustomConverter_MapsStringToInstant() {
//         // Arrange a mock Converter that maps "custom" → Instant.ofEpochMilli(0)
//         Converter mockConverter = mock(Converter.class);
//         when(mockConverter.convert("custom", Instant.class)).thenReturn(Instant.ofEpochMilli(0L));
//         // Act
//         Date result = StringConversions.toSqlDate("custom", mockConverter);
//         // Assert
//         assertNotNull(result);
//         assertEquals(0L, result.getTime());
//     }

//     @Test
//     void toSqlDate_CustomConverter_ReturnsNull() {
//         // Mock converter returns null for the given key.
//         Converter mockConverter = mock(Converter.class);
//         when(mockConverter.convert("nullInstant", Instant.class)).thenReturn(null);
//         Date result = StringConversions.toSqlDate("nullInstant", mockConverter);
//         assertNull(result, "Converter returning null should lead to null result");
//     }

//     @Test
//     void toSqlDate_CustomConverter_ThrowsIllegalArgumentException() {
//         Converter mockConverter = mock(Converter.class);
//         when(mockConverter.convert("bad", Instant.class)).thenThrow(new IllegalArgumentException("bad input"));
//         IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> StringConversions.toSqlDate("bad", mockConverter));
//         assertEquals("bad input", ex.getMessage());
//     }

//     @Test
//     void toSqlDate_CustomConverter_ThrowsRuntimeException() {
//         Converter mockConverter = mock(Converter.class);
//         when(mockConverter.convert("trigger", Instant.class)).thenThrow(new RuntimeException("boom"));
//         RuntimeException ex = assertThrows(RuntimeException.class, () -> StringConversions.toSqlDate("trigger", mockConverter));
//         assertEquals("boom", ex.getMessage());
//     }

    @Test
    void toSqlDate_TimestampConversion() {
        Timestamp ts = Timestamp.from(Instant.ofEpochMilli(1_620_000_000_000L));
        Date result = StringConversions.toSqlDate(ts, converter);
        assertNotNull(result);
        assertEquals(1_620_000_000_000L, result.getTime());
    }

    @Test
    void toSqlDate_LocalDateLeapDay() {
        LocalDate ld = LocalDate.of(2020, 2, 29);
        Date result = StringConversions.toSqlDate(ld, converter);
        assertNotNull(result);
        // 2020‑02‑29T00:00:00Z
        assertEquals(1582934400000L, result.getTime());
    }

    @Test
    void toSqlDate_LocalDateTimeAssumedUTC() {
        LocalDateTime ldt = LocalDateTime.of(2021, 12, 31, 23, 59, 59);
        Date result = StringConversions.toSqlDate(ldt, converter);
        assertNotNull(result);
        // Treated as UTC → 2021‑12‑31T23:59:59Z
        assertEquals(1640995199000L, result.getTime());
    }

    @Test
    void toSqlDate_ZonedDateTimeNonUTC() {
        ZonedDateTime zdt = ZonedDateTime.of(2022, 1, 1, 0, 0, 0, 0, // UTC‑5
        ZoneId.of("America/New_York"));
        Date result = StringConversions.toSqlDate(zdt, converter);
        assertNotNull(result);
        // 2022‑01‑01T05:00:00Z in epoch millis
        assertEquals(1640998800000L, result.getTime());
    }

    @Test
    void toSqlDate_OffsetDateTimeConversion() {
        OffsetDateTime odt = OffsetDateTime.of(2022, 3, 14, 15, 9, 26, 0, // -04:00
        ZoneOffset.ofHoursMinutes(-4, 0));
        Date result = StringConversions.toSqlDate(odt, converter);
        assertNotNull(result);
        // Normalized to UTC → 2022‑03‑14T19:09:26Z
        assertEquals(1647284766000L, result.getTime());
    }

    @Test
    void toSqlDate_CalendarUTC() {
        Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        // 2020‑12‑01T00:00:00Z
        cal.setTimeInMillis(1_609_459_200_000L);
        Date result = StringConversions.toSqlDate(cal, converter);
        assertNotNull(result);
        assertEquals(1_609_459_200_000L, result.getTime());
    }

    @Test
    void toSqlDate_LongZero() {
        Long epoch = 0L;
        Date result = StringConversions.toSqlDate(epoch, converter);
        assertNotNull(result);
        assertEquals(0L, result.getTime());
    }

    @Test
    void toSqlDate_LongNegative() {
        // one day before epoch
        Long epoch = -86_400_000L;
        Date result = StringConversions.toSqlDate(epoch, converter);
        assertNotNull(result);
        assertEquals(-86_400_000L, result.getTime());
    }

    @Test
    void toSqlDate_InvalidIsoString_ThrowsDateTimeParseException() {
        // month 13 is illegal
        String badIso = "2020-13-01T00:00:00Z";
        assertThrows(DateTimeParseException.class, () -> StringConversions.toSqlDate(badIso, converter));
    }

    @Test
    void toSqlDate_NonParsableString_ThrowsDateTimeParseException() {
        String nonsense = "not-a-date";
        assertThrows(DateTimeParseException.class, () -> StringConversions.toSqlDate(nonsense, converter));
    }

    @Test
    void toSqlDate_DoubleUnsupported_ThrowsIllegalArgumentException() {
        Double source = 12_345.67;
        assertThrows(IllegalArgumentException.class, () -> StringConversions.toSqlDate(source, converter));
    }

    @Test
    void toSqlDate_NullConverterUnsupportedObject_ThrowsNullPointerException() {
        // no built‑in conversion
        Object source = new Object();
        assertThrows(NullPointerException.class, () -> StringConversions.toSqlDate(source, null));
    }
}