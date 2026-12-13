package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.time.*;
import java.util.*;
import java.util.concurrent.atomic.AtomicLong;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class LocalDateTimeConversions_toAtomicLong_Test {

    private Converter converter;

    @BeforeEach
    void setupBeforeEach() {
        // The Converter now requires a ConverterOptions instance.
//         converter = new Converter(new ConverterOptions());
    }

    /**
     * 1. Basic numeric types **
     */
    private static Stream<Arguments> basicNumericProvider() {
        return Stream.of(// truncates fractional part
        Arguments.of(Long.valueOf(12345L), 12345L), Arguments.of(Integer.valueOf(6789), 6789L), Arguments.of(new BigDecimal("123.456"), 123L), Arguments.of(new BigInteger("9876543210"), 9876543210L));
    }

    /**
     * 2. String inputs **
     */
    private static Stream<Arguments> stringInputProvider() {
        return Stream.of(// numeric string
        Arguments.of("12345", 12345L, null), // string with surrounding whitespace
        Arguments.of("  987  ", 987L, null), // non‑numeric string – should raise IllegalArgumentException
        Arguments.of("abc", null, IllegalArgumentException.class));
    }

    @Test
    void toAtomicLong_fromLong_returnsSameValue() {
        AtomicLong result = LocalDateTimeConversions.toAtomicLong(123L, converter);
        assertNotNull(result);
        assertEquals(123L, result.get());
    }

    @Test
    void toAtomicLong_fromInteger_returnsLongValue() {
        AtomicLong result = LocalDateTimeConversions.toAtomicLong(42, converter);
        assertNotNull(result);
        assertEquals(42L, result.get());
    }

    @Test
    void toAtomicLong_fromStringNumeric_returnsParsedLong() {
        AtomicLong result = LocalDateTimeConversions.toAtomicLong("456", converter);
        assertNotNull(result);
        assertEquals(456L, result.get());
    }

    @Test
    void toAtomicLong_fromDate_returnsDateTimeInMillis() {
        // epoch millis = 1000
        Date date = new Date(1_000L);
        AtomicLong result = LocalDateTimeConversions.toAtomicLong(date, converter);
        assertNotNull(result);
        assertEquals(1_000L, result.get());
    }

    @Test
    void toAtomicLong_fromCalendar_returnsCalendarTimeInMillis() {
        Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        cal.setTimeInMillis(2_500L);
        AtomicLong result = LocalDateTimeConversions.toAtomicLong(cal, converter);
        assertNotNull(result);
        assertEquals(2_500L, result.get());
    }

    @Test
    void toAtomicLong_fromInstant_returnsEpochMilli() {
        Instant instant = Instant.ofEpochMilli(3_000L);
        AtomicLong result = LocalDateTimeConversions.toAtomicLong(instant, converter);
        assertNotNull(result);
        assertEquals(3_000L, result.get());
    }

    @Test
    void toAtomicLong_fromLocalDateTime_returnsEpochMilliUsingUTC() {
        // The library converts LocalDateTime to epoch milliseconds using UTC
        LocalDateTime ldt = LocalDateTime.of(2023, Month.MARCH, 15, 10, 20, 30);
        long expected = ldt.toInstant(ZoneOffset.UTC).toEpochMilli();
        AtomicLong result = LocalDateTimeConversions.toAtomicLong(ldt, converter);
        assertNotNull(result);
        assertEquals(expected, result.get());
    }

    @Test
    void toAtomicLong_fromNull_returnsZero() {
        AtomicLong result = LocalDateTimeConversions.toAtomicLong(null, converter);
        assertNotNull(result);
        assertEquals(0L, result.get());
    }

//     @Test
//     void toAtomicLong_fromUnsupportedType_throwsException() {
//         // no built‑in conversion to long
//         Object unsupported = new Object();
//         assertThrows(ConversionException.class, () -> LocalDateTimeConversions.toAtomicLong(unsupported, converter));
//     }

    @ParameterizedTest(name = "basic numeric conversion: {0} -> {1}")
    @MethodSource("basicNumericProvider")
    void toAtomicLong_basicNumericTypes(Object from, long expected) {
        // Converter is optional for these simple numeric types, pass null as per spec
        AtomicLong result = LocalDateTimeConversions.toAtomicLong(from, null);
        assertNotNull(result);
        assertEquals(expected, result.get(), () -> "Expected AtomicLong value " + expected + " for input " + from);
    }

    @ParameterizedTest(name = "string conversion: \"{0}\"")
    @MethodSource("stringInputProvider")
    void toAtomicLong_stringInputs(String from, Long expectedValue, Class<? extends Throwable> expectedException) {
        if (expectedException == null) {
            AtomicLong result = LocalDateTimeConversions.toAtomicLong(from, null);
            assertNotNull(result);
            assertEquals(expectedValue.longValue(), result.get(), () -> "Expected parsed value " + expectedValue + " for input \"" + from + "\"");
        } else {
            assertThrows(expectedException, () -> LocalDateTimeConversions.toAtomicLong(from, null), () -> "Expected exception for input \"" + from + "\"");
        }
    }

    /**
     * 3. Null source object **
     */
    @Test
    void toAtomicLong_nullSource_throwsNullPointerException() {
        // The library’s toLong implementation throws NPE when the source is null.
        assertThrows(NullPointerException.class, () -> LocalDateTimeConversions.toAtomicLong(null, null), "Expected NullPointerException when source object is null");
    }

    /**
     * 4. Unsupported object type **
     */
    @Test
    void toAtomicLong_unsupportedObject_throwsIllegalArgumentException() {
        Object unsupported = new Object();
        assertThrows(IllegalArgumentException.class, () -> LocalDateTimeConversions.toAtomicLong(unsupported, null), "Unsupported object should cause IllegalArgumentException");
    }

    /**
     * 5. Boolean input **
     */
    @Test
    void toAtomicLong_booleanInput_throwsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> LocalDateTimeConversions.toAtomicLong(Boolean.TRUE, null), "Boolean input should cause IllegalArgumentException");
    }

    /**
     * 6. Character input **
     */
    @Test
    void toAtomicLong_characterInput_throwsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> LocalDateTimeConversions.toAtomicLong('A', null), "Character input should cause IllegalArgumentException");
    }

    /**
     * 7. Empty / whitespace‑only string **
     */
    @Test
    void toAtomicLong_whitespaceOnlyString_throwsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> LocalDateTimeConversions.toAtomicLong("   ", null), "Whitespace‑only string should cause IllegalArgumentException");
    }

    /**
     * 8. Date object without a Converter **
     */
    @Test
    void toAtomicLong_dateWithoutConverter_throwsIllegalArgumentException() {
        // any date instance
        Date date = new Date();
        assertThrows(IllegalArgumentException.class, () -> LocalDateTimeConversions.toAtomicLong(date, null), "Date without a Converter should cause IllegalArgumentException");
    }
}