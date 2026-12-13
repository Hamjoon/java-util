package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.junit.jupiter.MockitoExtension;
import java.time.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import org.mockito.Mock;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.sql.Timestamp;
import java.time.format.DateTimeParseException;
import java.util.*;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Stream;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OffsetDateTimeConversions_toLong_Test {

    /**
     * Shared {@link Converter} used by all test methods.
     */
    private static Converter converter;

    /**
     * Initialise the shared {@link Converter} once for the whole test class.
     */
    @BeforeAll
    static void setupBeforeAll() {
        // The Converter class now requires a ConverterOptions instance.
        // An empty/default options object gives the standard configuration.
//         converter = new Converter(new ConverterOptions());
    }

    static Stream<Arguments> validConversionProvider() {
        // 2021‑06‑01T12:00:00Z
        long epoch = 1622548800000L;
        Instant instant = Instant.ofEpochMilli(epoch);
        Date date = new Date(epoch);
        Timestamp timestamp = new Timestamp(epoch);
        LocalDateTime ldt = LocalDateTime.of(2021, 6, 1, 12, 0, 0);
        OffsetDateTime odtPlus2 = OffsetDateTime.of(2021, 6, 1, 12, 0, 0, 0, ZoneOffset.ofHours(2));
        ZonedDateTime zdtParis = ZonedDateTime.of(2021, 6, 1, 12, 0, 0, 0, ZoneId.of("Europe/Paris"));
        AtomicLong atomic = new AtomicLong(epoch);
        BigDecimal bd = new BigDecimal("1622548800000");
        BigInteger bi = new BigInteger("1622548800000");
        // Mocked converter for LocalDateTime → Instant (UTC)
        Converter ldtConverter = mock(Converter.class);
        when(ldtConverter.convert(eq(ldt), eq(Instant.class))).thenReturn(instant);
        return Stream.of(Arguments.of("Instant input should be returned unchanged as epoch milliseconds.", instant, null, epoch), Arguments.of("java.util.Date is converted to Instant and then to epoch milliseconds.", date, null, epoch), Arguments.of("java.sql.Timestamp is treated like a Date and converted to epoch milliseconds.", timestamp, null, epoch), Arguments.of("LocalDateTime converted via supplied Converter (UTC) to epoch milliseconds.", ldt, ldtConverter, epoch), Arguments.of("Long representing epoch milliseconds is returned directly.", epoch, null, epoch), Arguments.of("String containing a numeric epoch millisecond value is parsed and returned.", "1622548800000", null, epoch), Arguments.of("ISO‑8601 UTC date‑time string is parsed to an Instant and converted to epoch milliseconds.", "2021-06-01T12:00:00Z", null, epoch), // Additional supported types
        Arguments.of("OffsetDateTime with a +02:00 offset is converted to the corresponding UTC instant.", odtPlus2, null, 1622541600000L), Arguments.of("ZonedDateTime in Europe/Paris (UTC+02 in summer) is converted to the same UTC instant.", zdtParis, null, 1622541600000L), Arguments.of("AtomicLong containing epoch milliseconds is unwrapped and returned.", atomic, null, epoch), Arguments.of("BigDecimal representing a numeric epoch millisecond value is converted to long.", bd, null, epoch), Arguments.of("BigInteger representing a numeric epoch millisecond value is converted to long.", bi, null, epoch), // Boundary epoch values
        Arguments.of("The Unix epoch (1970‑01‑01T00:00:00Z) should be returned as 0.", new Date(0L), null, 0L), Arguments.of("Negative epoch milliseconds (before 1970) are preserved.", new Date(-1000L), null, -1000L), Arguments.of("String containing a negative numeric epoch millisecond value is parsed correctly.", "-1000", null, -1000L), // String parsing variations
        Arguments.of("ISO‑8601 string with a +02:00 offset is parsed to the correct UTC instant.", "2021-06-01T12:00:00+02:00", null, 1622541600000L));
    }

    static Stream<Arguments> exceptionProvider() {
        // Mocked converter that does NOT support conversion for LocalDateTime/LocalDate/LocalTime/OffsetTime
        Converter emptyMock = mock(Converter.class);
        when(emptyMock.convert(any(), any())).thenThrow(new IllegalArgumentException("Unsupported conversion"));
        return Stream.of(// String parsing errors
        Arguments.of("Non‑ISO format string should cause a NumberFormatException during parsing.", "2021-06-01 12:00:00", null, NumberFormatException.class), Arguments.of("Completely invalid numeric string should raise NumberFormatException.", "not-a-number", null, NumberFormatException.class), // Converter‑required scenarios (no suitable converter supplied)
        Arguments.of("LocalDateTime cannot be converted to an Instant without a Converter; IllegalArgumentException expected.", LocalDateTime.of(2021, 6, 1, 12, 0, 0), null, IllegalArgumentException.class), Arguments.of("LocalDate requires a Converter to define a time‑zone; IllegalArgumentException expected.", LocalDate.of(2021, 6, 1), null, IllegalArgumentException.class), // Null and error handling
        Arguments.of("Passing a null source object should result in a NullPointerException.", null, null, NullPointerException.class), Arguments.of("Unsupported type (Boolean) should trigger a ClassCastException.", Boolean.TRUE, null, ClassCastException.class), // Time‑only types requiring a converter
        Arguments.of("LocalTime cannot be converted to an Instant without a Converter; IllegalArgumentException expected.", LocalTime.of(12, 0, 0), null, IllegalArgumentException.class), Arguments.of("OffsetTime requires a Converter to resolve a date component; IllegalArgumentException expected.", OffsetTime.of(12, 0, 0, 0, ZoneOffset.ofHours(2)), null, IllegalArgumentException.class), // String parsing errors (invalid ISO‑8601)
        Arguments.of("Month value 13 is invalid; parsing should throw DateTimeParseException.", "2021-13-01T00:00:00Z", null, DateTimeParseException.class), Arguments.of("Hour value 24 is not allowed in ISO‑8601; parsing should raise DateTimeParseException.", "2021-06-01T24:00:00Z", null, DateTimeParseException.class), // Numeric overflow errors
        Arguments.of("String value exceeds Long.MAX_VALUE; parsing to long should throw NumberFormatException.", "9223372036854775808", null, NumberFormatException.class), Arguments.of("BigDecimal value is out of the range of long; longValueExact() should raise ArithmeticException.", new BigDecimal("9223372036854775808"), null, ArithmeticException.class), Arguments.of("BigInteger value exceeds long range; converting to long should throw ArithmeticException.", new BigInteger("9223372036854775808"), null, ArithmeticException.class), // Unsupported numeric type
        Arguments.of("Float is not a supported source type for toLong; conversion should result in ClassCastException.", Float.valueOf(123.45f), null, ClassCastException.class));
    }

    /**
     * Verify that an {@link OffsetDateTime} is correctly converted to the number of
     * milliseconds since the epoch.
     */
    @Test
    void toLong_fromOffsetDateTime_returnsEpochMilli() {
        // GIVEN
        OffsetDateTime odt = OffsetDateTime.of(2023, 1, 2, 3, 4, 5, 0, ZoneOffset.UTC);
        long expected = odt.toInstant().toEpochMilli();
        // WHEN
        long actual = OffsetDateTimeConversions.toLong(odt, converter);
        // THEN
        assertEquals(expected, actual, "The epoch milli value derived from OffsetDateTime should match the value returned by toLong");
    }

    /**
     * Verify that a legacy {@link java.util.Date} is converted to the same epoch milli
     * value that {@code Date#getTime()} returns.
     */
    @Test
    void toLong_fromDate_returnsSameAsDateGetTime() {
        // GIVEN
        // current instant
        Date date = new Date();
        long expected = date.getTime();
        // WHEN
        long actual = OffsetDateTimeConversions.toLong(date, converter);
        // THEN
        assertEquals(expected, actual, "toLong(Date) should produce the same millisecond value as Date#getTime()");
    }

    /**
     * Verify the behaviour when {@code null} is supplied as the source object.
     * The underlying {@link Converter} returns {@code null} for a null source,
     * which causes {@link OffsetDateTimeConversions#toInstant(Object, Converter)}
     * to throw a {@link NullPointerException} when it attempts to call
     * {@code toEpochMilli()} on the resulting {@code null} {@link Instant}.
     */
    @Test
    void toLong_fromNull_throwsNPE() {
        // GIVEN
        Object source = null;
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> OffsetDateTimeConversions.toLong(source, converter), "Calling toLong with a null source should result in a NullPointerException");
    }

    /**
     * Verify that a {@link String} representing an ISO‑8601 instant is correctly
     * interpreted via the {@link Converter}'s built‑in conversion logic.
     */
    @Test
    void toLong_fromIsoString_returnsCorrectEpochMilli() {
        // GIVEN
        String iso = "2023-01-02T03:04:05Z";
        Instant instant = Instant.parse(iso);
        long expected = instant.toEpochMilli();
        // WHEN
        long actual = OffsetDateTimeConversions.toLong(iso, converter);
        // THEN
        assertEquals(expected, actual, "A valid ISO‑8601 string should be converted to the correct epoch milli value");
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("validConversionProvider")
    void toLong_validConversions(String description, Object from, Converter customConverter, long expected) {
        long actual = OffsetDateTimeConversions.toLong(from, customConverter);
        assertEquals(expected, actual, description);
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("exceptionProvider")
    void toLong_expectedExceptions(String description, Object from, Converter customConverter, Class<? extends Throwable> expectedException) {
        assertThrows(expectedException, () -> OffsetDateTimeConversions.toLong(from, customConverter), description);
    }

    @Test
    void toLong_LocalDateTime_withCustomConverter_returnsEpochMilli() {
        // GIVEN
        LocalDateTime ldt = LocalDateTime.of(2021, 6, 1, 12, 0, 0);
        Instant expectedInstant = Instant.ofEpochMilli(1622548800000L);
        long expected = expectedInstant.toEpochMilli();
        Converter mockConverter = mock(Converter.class);
        // Assume the Converter API has a method: <T> T convert(Object source, Class<T> target)
        when(mockConverter.convert(eq(ldt), eq(Instant.class))).thenReturn(expectedInstant);
        // WHEN
        long actual = OffsetDateTimeConversions.toLong(ldt, mockConverter);
        // THEN
        assertEquals(expected, actual, "Custom Converter should translate LocalDateTime to the expected epoch milli");
    }
}