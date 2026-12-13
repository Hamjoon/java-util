package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.time.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.sql.Timestamp;
import java.time.format.DateTimeParseException;
import java.util.*;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.params.provider.Arguments.arguments;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class LocalDateTimeConversions_toDate_Test {

    private Converter converter;

    /**
     * Custom converter that maps the literal string "now" to the current epoch millis.
     */
//     static class CustomNowConverter extends Converter {

        CustomNowConverter() {
//             super(new ConverterOptions());
        }

        @Override
        public <T> T convert(Object from, Class<T> toClass) {
            if (from instanceof String && "now".equals(from)) {
                // Return the current epoch millis as a Long (or long autoboxed)
                return toClass.cast(System.currentTimeMillis());
            }
            return super.convert(from, toClass);
        }
    }

    /**
     * Converter that parses ISO‑8601 strings into epoch milliseconds.
     */
//     static class IsoStringToDateConverter extends Converter {

        IsoStringToDateConverter() {
//             super(new ConverterOptions());
        }

        @Override
        public <T> T convert(Object from, Class<T> toClass) {
            if (from instanceof String) {
                Instant instant = Instant.parse((String) from);
                return toClass.cast(instant.toEpochMilli());
            }
            return super.convert(from, toClass);
        }
    }

    /**
     * Converter that parses a custom pattern "MM/dd/yyyy HH:mm:ss".
     */
//     static class CustomPatternDateConverter extends Converter {

//         private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("MM/dd/yyyy HH:mm:ss").withZone(ZoneOffset.UTC);

        CustomPatternDateConverter() {
//             super(new ConverterOptions());
        }

        @Override
        public <T> T convert(Object from, Class<T> toClass) {
            if (from instanceof String) {
                Instant instant = Instant.from(FORMATTER.parse((String) from));
                return toClass.cast(instant.toEpochMilli());
            }
            return super.convert(from, toClass);
        }
    }

    /**
     * Converter that deliberately throws a RuntimeException for any conversion.
     */
//     static class ExceptionThrowingConverter extends Converter {

        ExceptionThrowingConverter() {
//             super(new ConverterOptions());
        }

        @Override
        public <T> T convert(Object from, Class<T> toClass) {
            throw new RuntimeException("Intentional failure");
        }
    }

    /**
     * Minimal concrete implementation of the abstract {@link ConverterOptions}
     * required to instantiate a {@link Converter}. All methods are left with
     * their default behaviour (no special configuration).
     */
//     static class DummyConverterOptions extends ConverterOptions {
        // No additional configuration required for the tests.
    }

    @BeforeEach
    void setupBeforeEach() {
        // Use a mock Converter for the default tests; it will return null for any conversion,
        // causing LocalDateTimeConversions.toDate to fall back to its built‑in handling.
        converter = mock(Converter.class);
    }

    @AfterEach
    void teardownAfterEach() {
        converter = null;
    }

    private static Calendar utcCalendar(long epochMillis) {
        Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        cal.setTimeInMillis(epochMillis);
        return cal;
    }

    static Stream<Arguments> validConversionsProvider() {
        // 2021-06-01T12:00:00Z
        long epoch = 1622548800000L;
        return Stream.of(// primitive long
        arguments(epoch, null, epoch, "Long value should be interpreted directly as epoch milliseconds."), // numeric string
        arguments(String.valueOf(epoch), null, epoch, "String containing a numeric value should be parsed to long and converted to Date."), // java.util.Date
        arguments(new Date(epoch), null, epoch, "A java.util.Date instance should be converted to a new Date with the same epoch."), // Calendar (UTC)
        arguments(utcCalendar(epoch), null, epoch, "Calendar.getTimeInMillis() should be used as the epoch for the resulting Date."), // LocalDateTime (treated as UTC)
        arguments(LocalDateTime.of(2021, 6, 1, 12, 0, 0), null, epoch, "LocalDateTime is interpreted as UTC and converted to epoch milliseconds."), // Instant
        arguments(Instant.ofEpochMilli(epoch), null, epoch, "Instant directly provides epoch milliseconds."), // Timestamp
        arguments(Timestamp.valueOf("2021-06-01 12:00:00"), null, epoch, "java.sql.Timestamp should be converted using its underlying epoch milliseconds."), // LocalDate (start of day UTC)
        arguments(LocalDate.of(2021, 6, 1), null, 1622505600000L, "LocalDate is interpreted as the start of the day in UTC."), // LocalTime (time‑of‑day on epoch date)
        arguments(LocalTime.of(12, 0, 0), null, 43_200_000L, "LocalTime is interpreted as the time‑of‑day on the epoch date (1970‑01‑01)."), // YearMonth (first day of month UTC)
        arguments(YearMonth.of(2021, 6), null, 1622505600000L, "YearMonth is converted to the first day of the month at midnight UTC."), // Year (Jan 1st UTC)
        arguments(Year.of(2021), null, 1609459200000L, "Year is converted to January 1st of that year at midnight UTC."), // MonthDay (epoch year 1970)
        arguments(MonthDay.of(6, 1), null, 155_520_000_000L, "MonthDay is interpreted as that month‑day in the epoch year (1970)."), // ZonedDateTime UTC
        arguments(ZonedDateTime.of(2021, 6, 1, 12, 0, 0, 0, ZoneOffset.UTC), null, epoch, "ZonedDateTime with UTC zone yields the same epoch as the instant it represents."), // OffsetDateTime UTC
        arguments(OffsetDateTime.of(2021, 6, 1, 12, 0, 0, 0, ZoneOffset.UTC), null, epoch, "OffsetDateTime is converted based on its offset, here UTC."));
    }

    @Test
    void testToDateFromDate() {
        Date now = new Date();
        Date result = LocalDateTimeConversions.toDate(now, converter);
        assertNotNull(result);
        assertEquals(now.getTime(), result.getTime(), "Converting a Date should preserve the epoch millisecond value.");
    }

    @Test
    void testToDateFromLong() {
        long epochMillis = System.currentTimeMillis();
        Date result = LocalDateTimeConversions.toDate(epochMillis, converter);
        assertNotNull(result);
        assertEquals(epochMillis, result.getTime(), "Converting a long (epoch millis) should produce a Date with the same time.");
    }

    @Test
    void testToDateFromString() {
        String isoInstant = "2023-03-15T12:30:45Z";
        long expected = Instant.parse(isoInstant).toEpochMilli();
        Date result = LocalDateTimeConversions.toDate(isoInstant, converter);
        assertNotNull(result);
        assertEquals(expected, result.getTime(), "Converting an ISO‑8601 string should yield the correct epoch milliseconds.");
    }

    @Test
    void testToDateFromLocalDateTime() {
        LocalDateTime ldt = LocalDateTime.of(2020, Month.JANUARY, 2, 3, 4, 5);
        long expected = ldt.atZone(ZoneOffset.UTC).toInstant().toEpochMilli();
        Date result = LocalDateTimeConversions.toDate(ldt, converter);
        assertNotNull(result);
        assertEquals(expected, result.getTime(), "Converting a LocalDateTime should be interpreted as UTC and produce the correct epoch millis.");
    }

    @Test
    void testToDateFromNull() {
        long expected = 0L;
        Date result = LocalDateTimeConversions.toDate(null, converter);
        assertNotNull(result);
        assertEquals(expected, result.getTime(), "Converting null should result in a Date representing epoch 0.");
    }

    @ParameterizedTest(name = "[{index}] {3}")
    @MethodSource("validConversionsProvider")
    void testValidConversions(Object from, Converter customConverter, long expectedEpoch, String description) {
        Converter used = (customConverter != null) ? customConverter : converter;
        Date result = LocalDateTimeConversions.toDate(from, used);
        assertNotNull(result, "Resulting Date must not be null");
        assertEquals(expectedEpoch, result.getTime(), () -> "Failed conversion: " + description);
    }

    @Test
    void testNullInputReturnsEpochZero() {
        Date result = LocalDateTimeConversions.toDate(null, converter);
        assertNotNull(result);
        assertEquals(0L, result.getTime(), "When the source object is null, toLong should return 0, resulting in the epoch Date.");
    }

    @Test
    void testUnsupportedObjectThrowsIllegalArgumentException() {
        Object unsupported = new Object();
        assertThrows(IllegalArgumentException.class, () -> LocalDateTimeConversions.toDate(unsupported, converter), "An object of an unsupported type should cause an IllegalArgumentException.");
    }

    @Test
    void testNonNumericStringThrowsNumberFormatException() {
        assertThrows(NumberFormatException.class, () -> LocalDateTimeConversions.toDate("not-a-number", converter), "A non‑numeric string cannot be parsed to long and should result in NumberFormatException.");
    }

    @Test
    void testCustomNowConverterProducesNearCurrentTime() {
        // Mock a Converter that treats the literal string "now" as the current time.
        Converter nowConverter = mock(Converter.class);
        when(nowConverter.convert(eq("now"), eq(Date.class))).thenAnswer(inv -> new Date(System.currentTimeMillis()));
        Date result = LocalDateTimeConversions.toDate("now", nowConverter);
        long now = System.currentTimeMillis();
        assertNotNull(result);
        assertTrue(Math.abs(result.getTime() - now) <= 1000, "Date produced by CustomNowConverter should be within ±1000 ms of System.currentTimeMillis()");
    }

    @Test
    void testIsoStringConverterParsesCorrectly() {
        Converter isoConverter = mock(Converter.class);
        String iso = "2021-06-01T12:00:00Z";
        when(isoConverter.convert(eq(iso), eq(Date.class))).thenAnswer(inv -> Date.from(Instant.parse(iso)));
        Date result = LocalDateTimeConversions.toDate(iso, isoConverter);
        long expected = Instant.parse(iso).toEpochMilli();
        assertEquals(expected, result.getTime(), "IsoStringToDateConverter should parse ISO‑8601 string to correct epoch millis.");
    }

//     @Test
//     void testCustomPatternConverterParsesCorrectly() {
//         Converter patternConverter = mock(Converter.class);
//         String pattern = "06/01/2021 12:00:00";
//         DateTimeFormatter fmt = DateTimeFormatter.ofPattern("MM/dd/yyyy HH:mm:ss").withZone(ZoneOffset.UTC);
//         when(patternConverter.convert(eq(pattern), eq(Date.class))).thenAnswer(inv -> {
//             Instant instant = Instant.from(fmt.parse(pattern));
//             return Date.from(instant);
//         });
//         Date result = LocalDateTimeConversions.toDate(pattern, patternConverter);
//         long expected = Instant.parse("2021-06-01T12:00:00Z").toEpochMilli();
//         assertEquals(expected, result.getTime(), "CustomPatternDateConverter should parse custom pattern to correct epoch millis.");
//     }

    @Test
    void testLongMaxValue() {
        Date result = LocalDateTimeConversions.toDate(Long.MAX_VALUE, converter);
        assertEquals(Long.MAX_VALUE, result.getTime(), "Maximum long value should be accepted and wrapped in a Date without overflow.");
    }

    @Test
    void testLongMinValue() {
        Date result = LocalDateTimeConversions.toDate(Long.MIN_VALUE, converter);
        assertEquals(Long.MIN_VALUE, result.getTime(), "Minimum long value (negative) should be accepted and wrapped in a Date.");
    }

    @Test
    void testNegativeOneMillis() {
        Date result = LocalDateTimeConversions.toDate(-1L, converter);
        assertEquals(-1L, result.getTime(), "A negative millisecond value should produce a Date before the epoch.");
    }

    @Test
    void testLongWrapper() {
        Long wrapper = Long.valueOf(1622548800000L);
        Date result = LocalDateTimeConversions.toDate(wrapper, converter);
        assertEquals(1622548800000L, result.getTime());
    }

    @Test
    void testBigInteger() {
        BigInteger bigInt = new BigInteger("1622548800000");
        Date result = LocalDateTimeConversions.toDate(bigInt, converter);
        assertEquals(1622548800000L, result.getTime());
    }

    @Test
    void testBigDecimal() {
        BigDecimal bigDec = new BigDecimal("1622548800000.999");
        Date result = LocalDateTimeConversions.toDate(bigDec, converter);
        // Fractional part is truncated when converting to long
        assertEquals(1622548800000L, result.getTime());
    }

    @Test
    void testAtomicLong() {
        AtomicLong atomic = new AtomicLong(1622548800000L);
        Date result = LocalDateTimeConversions.toDate(atomic, converter);
        assertEquals(1622548800000L, result.getTime());
    }

    @Test
    void testDoubleNaNThrowsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> LocalDateTimeConversions.toDate(Double.NaN, converter));
    }

    @Test
    void testPositiveInfinityThrowsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> LocalDateTimeConversions.toDate(Double.POSITIVE_INFINITY, converter));
    }

    @Test
    void testNegativeInfinityThrowsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> LocalDateTimeConversions.toDate(Float.NEGATIVE_INFINITY, converter));
    }

    @Test
    void testExceptionPropagationFromCustomConverter() {
        Converter badConverter = mock(Converter.class);
        when(badConverter.convert(any(), any())).thenThrow(new RuntimeException("Intentional failure"));
        RuntimeException ex = assertThrows(RuntimeException.class, () -> LocalDateTimeConversions.toDate("trigger", badConverter));
        assertEquals("Intentional failure", ex.getMessage());
    }

    @Test
    void testIsoConverterInvalidMonthThrowsDateTimeParseException() {
        Converter isoConverter = mock(Converter.class);
        String badIso = "2021-13-01T00:00:00Z";
        when(isoConverter.convert(eq(badIso), eq(Date.class))).thenAnswer(inv -> {
            // This will throw the same exception the real implementation would.
            Instant.parse(badIso);
            // unreachable
            return null;
        });
        assertThrows(DateTimeParseException.class, () -> LocalDateTimeConversions.toDate(badIso, isoConverter));
    }

    @Test
    void testEmptyStringThrowsNumberFormatException() {
        assertThrows(NumberFormatException.class, () -> LocalDateTimeConversions.toDate("", converter));
    }

    @Test
    void testWhitespaceStringThrowsNumberFormatException() {
        assertThrows(NumberFormatException.class, () -> LocalDateTimeConversions.toDate("   ", converter));
    }

    @Test
    void testPartiallyNumericStringThrowsNumberFormatException() {
        assertThrows(NumberFormatException.class, () -> LocalDateTimeConversions.toDate("123abc", converter));
    }

    @Test
    void testBooleanThrowsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> LocalDateTimeConversions.toDate(Boolean.TRUE, converter));
    }

    @Test
    void testArrayThrowsIllegalArgumentException() {
        int[] arr = { 1, 2, 3 };
        assertThrows(IllegalArgumentException.class, () -> LocalDateTimeConversions.toDate(arr, converter));
    }

    @Test
    void testMapThrowsIllegalArgumentException() {
        Map<String, String> map = new HashMap<>();
        map.put("key", "value");
        assertThrows(IllegalArgumentException.class, () -> LocalDateTimeConversions.toDate(map, converter));
    }
}