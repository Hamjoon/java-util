package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.sql.Timestamp;
import java.time.*;
import java.util.*;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;
import org.mockito.Mock;

@ExtendWith(MockitoExtension.class)
class DateConversions_toCalendar_Test {

    /**
     * Shared {@link Converter} instance used by all test methods.
     */
    private Converter converter;

    /**
     * Mocked {@link ConverterOptions} – the real class is abstract.
     */
    @Mock
    private ConverterOptions mockOptions;

    @BeforeEach
    void setupBeforeEach() {
        // Use a mocked options instance – the Converter only needs a non‑null reference.
        converter = new Converter(mockOptions);
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC and avoid accidental reuse between tests.
        converter = null;
    }

    private static Stream<Arguments> successfulConversionProvider() {
        ZoneId zone = ZoneId.systemDefault();
        return Stream.of(// Plain long
        Arguments.of("Long epoch millis", 1609459200000L, 1609459200000L), // Integer (auto‑widened)
        Arguments.of("Integer source", 12345, 12345L), // Numeric String (trimmed)
        Arguments.of("Numeric String", "1622559600000", 1622559600000L), // java.util.Date
        Arguments.of("java.util.Date", new Date(1672531199000L), 1672531199000L), // java.sql.Timestamp
        Arguments.of("java.sql.Timestamp", Timestamp.valueOf("2023-01-01 12:34:56.789"), Timestamp.valueOf("2023-01-01 12:34:56.789").getTime()), // java.time.Instant
        Arguments.of("Instant", Instant.ofEpochMilli(1680000000000L), 1680000000000L), // LocalDateTime (system default zone)
        Arguments.of("LocalDateTime", LocalDateTime.of(2022, 5, 15, 10, 30, 0), LocalDateTime.of(2022, 5, 15, 10, 30, 0).atZone(zone).toInstant().toEpochMilli()), // LocalDate (midnight)
        Arguments.of("LocalDate", LocalDate.of(2023, 3, 1), LocalDate.of(2023, 3, 1).atStartOfDay(zone).toInstant().toEpochMilli()), // LocalTime (1970‑01‑01)
        Arguments.of("LocalTime", LocalTime.of(13, 45, 30), LocalTime.of(13, 45, 30).atDate(LocalDate.ofEpochDay(0)).atZone(zone).toInstant().toEpochMilli()), // ZonedDateTime (UTC+02:00)
        Arguments.of("ZonedDateTime", ZonedDateTime.of(2022, 12, 31, 23, 59, 59, 0, ZoneId.of("UTC+02:00")), ZonedDateTime.of(2022, 12, 31, 23, 59, 59, 0, ZoneId.of("UTC+02:00")).toInstant().toEpochMilli()), // OffsetDateTime (UTC‑05:00)
        Arguments.of("OffsetDateTime", OffsetDateTime.of(2022, 12, 31, 23, 59, 59, 0, ZoneOffset.ofHours(-5)), OffsetDateTime.of(2022, 12, 31, 23, 59, 59, 0, ZoneOffset.ofHours(-5)).toInstant().toEpochMilli()), // java.sql.Date (midnight)
        Arguments.of("java.sql.Date", java.sql.Date.valueOf("2022-06-15"), java.sql.Date.valueOf("2022-06-15").toLocalDate().atStartOfDay(zone).toInstant().toEpochMilli()), // Calendar source (UTC)
        Arguments.of("Calendar (UTC)", Calendar.getInstance(TimeZone.getTimeZone("UTC")), Calendar.getInstance(TimeZone.getTimeZone("UTC")).getTimeInMillis()), // String with leading/trailing whitespace
        Arguments.of("String with whitespace", "   987654321   ", 987654321L), // Long.MAX_VALUE
        Arguments.of("Long.MAX_VALUE", Long.MAX_VALUE, Long.MAX_VALUE), // Long.MIN_VALUE
        Arguments.of("Long.MIN_VALUE", Long.MIN_VALUE, Long.MIN_VALUE), // BigDecimal (fraction truncated)
        Arguments.of("BigDecimal with fraction", new BigDecimal("12345.987"), 12345L), // BigInteger
        Arguments.of("BigInteger", new BigInteger("9876543210"), 9876543210L), // AtomicLong
        Arguments.of("AtomicLong", new AtomicLong(55555555L), 55555555L));
    }

    private static Stream<Arguments> unsupportedSourceProvider() {
        return Stream.of(Arguments.of("Boolean source", Boolean.TRUE), Arguments.of("Arbitrary Object", new Object()), Arguments.of("UUID source", UUID.randomUUID()), Arguments.of("Array source", new int[] { 1, 2, 3 }));
    }

    @Test
    void toCalendar_fromLong_returnsCalendarWithSameInstant() {
        // GIVEN
        // 2021‑06‑01T00:00:00Z
        long epochMillis = 1_622_548_800_000L;
        // WHEN
        Calendar cal = DateConversions.toCalendar(epochMillis, converter);
        // THEN
        assertNotNull(cal, "Calendar should not be null");
        assertEquals(epochMillis, cal.getTimeInMillis(), "Calendar time should match the supplied long value");
    }

    @Test
    void toCalendar_fromStringNumeric_returnsCalendarWithSameInstant() {
        // GIVEN
        // same instant as above
        String epochString = "1622548800000";
        long expected = Long.parseLong(epochString);
        // WHEN
        Calendar cal = DateConversions.toCalendar(epochString, converter);
        // THEN
        assertNotNull(cal);
        assertEquals(expected, cal.getTimeInMillis(), "Calendar time should match the numeric string value");
    }

    @Test
    void toCalendar_fromDate_returnsCalendarWithSameInstant() {
        // GIVEN
        // 2021‑06‑01T00:00:00Z
        Date date = new Date(1_622_548_800_000L);
        // WHEN
        Calendar cal = DateConversions.toCalendar(date, converter);
        // THEN
        assertNotNull(cal);
        assertEquals(date.getTime(), cal.getTimeInMillis(), "Calendar time should match the Date's epoch milliseconds");
    }

    @Test
    void toCalendar_fromCalendar_returnsSameInstant() {
        // GIVEN
        Calendar source = Calendar.getInstance();
        source.setTimeInMillis(1_622_548_800_000L);
        // WHEN
        Calendar result = DateConversions.toCalendar(source, converter);
        // THEN
        assertNotNull(result);
        assertEquals(source.getTimeInMillis(), result.getTimeInMillis(), "Resulting Calendar should preserve the original instant");
    }

    @Test
    void toCalendar_fromNull_returnsNull() {
        // GIVEN
        Object nullSource = null;
        // WHEN
        Calendar cal = DateConversions.toCalendar(nullSource, converter);
        // THEN
        // The Converter returns null for object targets when the source is null.
        assertNull(cal, "Converting a null source should produce a null Calendar");
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("successfulConversionProvider")
    void toCalendar_successfulConversions(String description, Object source, long expectedMillis) {
        // WHEN
        Calendar cal = DateConversions.toCalendar(source, converter);
        // THEN
        assertNotNull(cal, description);
        assertEquals(expectedMillis, cal.getTimeInMillis(), description);
    }

    @Test
    void toCalendar_nullSource_throwsNullPointerException() {
        // GIVEN
        Object nullSource = null;
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> DateConversions.toCalendar(nullSource, converter), "Converting a null source should throw NullPointerException");
    }

    @Test
    void toCalendar_nullConverter_throwsNullPointerException() {
        // GIVEN
        Object source = 12345L;
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> DateConversions.toCalendar(source, null), "A null Converter reference should throw NullPointerException");
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("unsupportedSourceProvider")
    void toCalendar_unsupportedSource_throwsIllegalArgumentException(String description, Object source) {
        assertThrows(IllegalArgumentException.class, () -> DateConversions.toCalendar(source, converter), description);
    }

    @Test
    void toCalendar_emptyString_throwsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> DateConversions.toCalendar("", converter), "Empty string should cause IllegalArgumentException");
    }

    @Test
    void toCalendar_nonNumericString_throwsNumberFormatException() {
        assertThrows(NumberFormatException.class, () -> DateConversions.toCalendar("notANumber", converter), "Non‑numeric string should cause NumberFormatException");
    }

    @Test
    void toCalendar_hexString_throwsNumberFormatException() {
        assertThrows(NumberFormatException.class, () -> DateConversions.toCalendar("0x10", converter), "Hexadecimal notation should not be supported and cause NumberFormatException");
    }

    @Test
    void toCalendar_whitespaceOnlyString_throwsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> DateConversions.toCalendar("   ", converter), "String containing only whitespace should cause IllegalArgumentException");
    }

    @Test
    void toCalendar_DoubleNaN_throwsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> DateConversions.toCalendar(Double.NaN, converter), "NaN cannot be converted to a long epoch");
    }

    @Test
    void toCalendar_DoublePositiveInfinity_throwsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> DateConversions.toCalendar(Double.POSITIVE_INFINITY, converter), "Positive infinity cannot be converted to a long epoch");
    }

    @Test
    void toCalendar_DoubleWithFraction_throwsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> DateConversions.toCalendar(12345.678, converter), "Finite double with fractional part should be rejected");
    }

    @Test
    void toCalendar_FloatWithFraction_throwsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> DateConversions.toCalendar(Float.valueOf(9876.543f), converter), "Float with fractional part should be rejected");
    }

    @Test
    void toCalendar_BigDecimalOverflow_throwsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> DateConversions.toCalendar(new BigDecimal("9223372036854775808"), converter), "BigDecimal exceeding Long.MAX_VALUE should cause IllegalArgumentException");
    }

    @Test
    void toCalendar_BigIntegerOverflow_throwsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> DateConversions.toCalendar(new BigInteger("9223372036854775808"), converter), "BigInteger exceeding Long.MAX_VALUE should cause IllegalArgumentException");
    }

    @Test
    void toCalendar_StringOverflow_throwsNumberFormatException() {
        assertThrows(NumberFormatException.class, () -> DateConversions.toCalendar("9223372036854775808", converter), "String representation larger than Long.MAX_VALUE should cause NumberFormatException");
    }

    @Test
    void toCalendar_LocalDateTimeOverflow_throwsArithmeticException() {
        // This date is far beyond the range representable by a long epoch millis.
        LocalDateTime ldt = LocalDateTime.of(292278994, 8, 17, 7, 12, 55);
        assertThrows(ArithmeticException.class, () -> DateConversions.toCalendar(ldt, converter), "Extremely large LocalDateTime should cause ArithmeticException");
    }

    @Test
    void toCalendar_InstantOverflow_throwsArithmeticException() {
        // Instant with epoch seconds just beyond Long.MAX_VALUE / 1000
        Instant instant = Instant.ofEpochSecond(Long.MAX_VALUE / 1000 + 1);
        assertThrows(ArithmeticException.class, () -> DateConversions.toCalendar(instant, converter), "Instant beyond Long.MAX_VALUE milliseconds should cause ArithmeticException");
    }
}
