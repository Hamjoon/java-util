package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.time.*;
import java.util.*;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Stream;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class DateConversions_toMap_Test {

    /**
     * Converter used for the tests – created fresh for each test to avoid state leakage.
     */
    private Converter converter;

    /**
     * Fresh mock for every test – created in the {@code @BeforeEach} method.
     */
    @Mock
    private Converter mockConverter;

    @BeforeEach
    void setupBeforeEach() {
        // The Converter requires a ConverterOptions instance; using the default options.
//         converter = new Converter(new ConverterOptions());
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly release the reference – not strictly required but keeps the pattern clear.
        converter = null;
    }

    /* --------------------------------------------------------------
     *  Data provider for successful conversions.
     * -------------------------------------------------------------- */
    private static Stream<Arguments> successfulConversionProvider() {
        return Stream.of(// Null handling – source null, converter returns null (handled in separate test)
        // Standard java.util.Date
        Arguments.of("Standard java.util.Date (epoch)", new Date(0L), "1970-01-01T00:00:00.000Z"), Arguments.of("LocalDateTime with millis", LocalDateTime.of(2023, 5, 15, 13, 45, 30, 123_000_000), "2023-05-15T13:45:30.123"), // java.time.Instant
        Arguments.of("Instant (epoch‑millis)", Instant.ofEpochMilli(1684233930123L), "2023-05-16T13:45:30.123Z"), // java.sql.Date (date only)
        Arguments.of("SQL Date", java.sql.Date.valueOf(LocalDate.of(2022, 12, 31)), "2022-12-31"), // java.sql.Timestamp
        Arguments.of("SQL Timestamp", java.sql.Timestamp.valueOf(LocalDateTime.of(2022, 12, 31, 23, 59, 59, 999_000_000)), "2022-12-31T23:59:59.999"), // Custom converter – upper‑case transformation
        Arguments.of("Custom UpperCase Converter", "custom-object", "CUSTOM-OBJECT"), // java.time.LocalDate
        Arguments.of("LocalDate", LocalDate.of(2021, 12, 31), "2021-12-31"), // java.time.LocalTime
        Arguments.of("LocalTime with millis", LocalTime.of(23, 59, 59, 987_000_000), "23:59:59.987"), // ZonedDateTime with zone id
        Arguments.of("ZonedDateTime (Europe/Paris)", ZonedDateTime.of(2022, 3, 27, 2, 30, 0, 0, ZoneId.of("Europe/Paris")), "2022-03-27T02:30:00+01:00[Europe/Paris]"), // OffsetDateTime
        Arguments.of("OffsetDateTime (+05:30)", OffsetDateTime.of(2022, 6, 15, 12, 0, 0, 0, ZoneOffset.ofHoursMinutes(5, 30)), "2022-06-15T12:00:00+05:30"), // YearMonth
        Arguments.of("YearMonth", YearMonth.of(2020, 2), "2020-02"), // Year
        Arguments.of("Year", Year.of(1999), "1999"), // MonthDay (leap day)
        Arguments.of("MonthDay (leap day)", MonthDay.of(2, 29), "02-29"), // Calendar (UTC, epoch)
        Arguments.of("Calendar (epoch UTC)", getUtcCalendarAtEpoch(), "1970-01-01T00:00:00.000Z"), // AtomicLong (epoch millis)
        Arguments.of("AtomicLong (epoch millis)", new AtomicLong(1622548800123L), "2021-06-01T12:00:00.123Z"), // BigDecimal (scale > 3, rounded)
        Arguments.of("BigDecimal (scale > 3)", new BigDecimal("12345.678901"), "12345.679"), // BigInteger
        Arguments.of("BigInteger", new BigInteger("9876543210"), "9876543210"), // Far future LocalDateTime
        Arguments.of("Far future LocalDateTime (year 9999)", LocalDateTime.of(9999, 12, 31, 23, 59, 59, 999_000_000), "9999-12-31T23:59:59.999"), // Far past Date (negative epoch)
        Arguments.of("Far past Date (1960)", new Date(-315619200000L), "1960-01-01T00:00:00.000Z"));
    }

    /**
     * Helper to create a {@link Calendar} set to the epoch in UTC.
     */
    private static Calendar getUtcCalendarAtEpoch() {
        Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        cal.setTimeInMillis(0L);
        return cal;
    }

    @Test
    void toMap_ShouldReturnMapContainingDateString_ForNonNullDate() {
        // GIVEN
        Date now = new Date();
        // WHEN
        Map<String, Object> result = DateConversions.toMap(now, converter);
        // THEN
        assertNotNull(result, "Resulting map must not be null");
        assertEquals(1, result.size(), "Map must contain exactly one entry");
        assertTrue(result.containsKey(MapConversions.DATE), "Map must contain the DATE key");
        // The value must be the String representation produced by the Converter.
        String expected = converter.convert(now, String.class);
        assertEquals(expected, result.get(MapConversions.DATE), "Map value should be the string conversion of the supplied Date");
    }

    @Test
    void toMap_ShouldReturnMapWithNullValue_WhenSourceIsNull() {
        // GIVEN
        Object source = null;
        // WHEN
        Map<String, Object> result = DateConversions.toMap(source, converter);
        // THEN
        assertNotNull(result, "Resulting map must not be null even when source is null");
        assertEquals(1, result.size(), "Map must contain exactly one entry");
        assertTrue(result.containsKey(MapConversions.DATE), "Map must contain the DATE key");
        assertNull(result.get(MapConversions.DATE), "Value for DATE key must be null when source is null");
    }

    /* --------------------------------------------------------------
     *  Successful conversions – the converter returns a non‑null string.
     * -------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("successfulConversionProvider")
    void toMap_ShouldReturnMapWithConvertedString(String description, Object from, String converterResult) {
        // arrange – program the mock to return the expected string for the given input
        when(mockConverter.convert(eq(from), eq(String.class))).thenReturn(converterResult);
        // act
        Map<String, Object> result = DateConversions.toMap(from, mockConverter);
        // assert – map contract
        assertNotNull(result, "Resulting map must never be null");
        assertEquals(1, result.size(), "Map must contain exactly one entry");
        assertTrue(result.containsKey(MapConversions.DATE), "Map must contain the DATE key");
        assertEquals(converterResult, result.get(MapConversions.DATE), "Map value must be the string supplied by the Converter");
        // verify that the converter was called exactly once with the correct arguments
        verify(mockConverter, times(1)).convert(eq(from), eq(String.class));
    }

    /* --------------------------------------------------------------
     *  Exceptional cases – null converter, converter throwing, etc.
     * -------------------------------------------------------------- */
    @Test
    void toMap_ShouldPropagateNullPointerException_WhenConverterIsNull() {
        Date date = new Date();
        assertThrows(NullPointerException.class, () -> DateConversions.toMap(date, null), "A null Converter should cause a NPE (propagated from toString)");
    }

    @Test
    void toMap_ShouldStoreNullValue_WhenConverterReturnsNull() {
        Date epoch = new Date(0L);
        when(mockConverter.convert(eq(epoch), eq(String.class))).thenReturn(null);
        Map<String, Object> result = DateConversions.toMap(epoch, mockConverter);
        assertNotNull(result);
        assertEquals(1, result.size());
        assertTrue(result.containsKey(MapConversions.DATE));
        assertNull(result.get(MapConversions.DATE), "Converter returned null → map value must be null");
    }

    @Test
    void toMap_ShouldPropagateRuntimeException_FromConverter() {
        String trigger = "trigger";
        when(mockConverter.convert(eq(trigger), eq(String.class))).thenThrow(new RuntimeException("converter failure"));
        RuntimeException ex = assertThrows(RuntimeException.class, () -> DateConversions.toMap(trigger, mockConverter), "Exceptions from the Converter must not be swallowed");
        assertEquals("converter failure", ex.getMessage());
    }

    @Test
    void toMap_ShouldPropagateIllegalArgumentException_ForUnsupportedSource() {
        Object unsupported = new Object();
        when(mockConverter.convert(eq(unsupported), eq(String.class))).thenThrow(new IllegalArgumentException("unsupported type"));
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> DateConversions.toMap(unsupported, mockConverter));
        assertEquals("unsupported type", ex.getMessage());
    }
}