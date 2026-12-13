package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.time.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.sql.Timestamp;
import java.util.*;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class BigIntegerConversions_toOffsetDateTime_Test {

    private static Converter converter;

    @BeforeAll
    static void setupBeforeAll() {
//         converter = new Converter(new ConverterOptions());
    }

    private static Stream<Arguments> validConversionProvider() {
        // a fixed instant used for all test cases
        Instant instant = Instant.parse("2023-06-01T12:34:56Z");
        // Expected OffsetDateTime when using UTC (for sources that are UTC based)
        OffsetDateTime utcOffsetDateTime = OffsetDateTime.ofInstant(instant, ZoneOffset.UTC);
        // Expected OffsetDateTime when using the system default zone (for sources that have no explicit zone)
        ZoneId systemZone = ZoneId.systemDefault();
        OffsetDateTime systemOffsetDateTime = OffsetDateTime.ofInstant(instant, systemZone);
        // ZonedDateTime source (New York) – the expected result is its OffsetDateTime representation
        ZonedDateTime nyZonedDateTime = ZonedDateTime.ofInstant(instant, ZoneId.of("America/New_York"));
        OffsetDateTime nyOffsetDateTime = nyZonedDateTime.toOffsetDateTime();
        // Calendar sources
        Calendar utcCalendar = createUtcCalendar(instant);
        Calendar nyCalendar = createCalendarWithZone("America/New_York", instant);
        // Timestamp source (inherits from java.util.Date)
        Timestamp timestamp = Timestamp.from(instant);
        return Stream.of(Arguments.of("OffsetDateTime source (UTC)", utcOffsetDateTime, utcOffsetDateTime), Arguments.of("ZonedDateTime source (America/New_York)", nyZonedDateTime, nyOffsetDateTime), Arguments.of("Date source (UTC instant)", Date.from(instant), utcOffsetDateTime), Arguments.of("UTC Calendar source", utcCalendar, utcOffsetDateTime), Arguments.of("Calendar with zone source (America/New_York)", nyCalendar, nyOffsetDateTime), Arguments.of("Instant source (system default zone)", instant, systemOffsetDateTime), Arguments.of("Timestamp source (UTC instant)", timestamp, utcOffsetDateTime));
    }

    private static Stream<Arguments> invalidConversionProvider() {
        return Stream.of(Arguments.of("Unsupported type – String", "just a plain string", IllegalArgumentException.class), Arguments.of("Null source", null, NullPointerException.class), Arguments.of("Null converter", Instant.now(), NullPointerException.class), Arguments.of("Unsupported type – UUID", UUID.randomUUID(), IllegalArgumentException.class), Arguments.of("Unsupported type – BigInteger", BigInteger.valueOf(123456789L), IllegalArgumentException.class), Arguments.of("Unsupported type – LocalTime", LocalTime.of(14, 30, 0), IllegalArgumentException.class), Arguments.of("Unsupported type – OffsetTime", OffsetTime.of(14, 30, 0, 0, ZoneOffset.ofHours(2)), IllegalArgumentException.class), Arguments.of("Unsupported type – Duration", Duration.ofHours(5), IllegalArgumentException.class), Arguments.of("Unsupported type – BigDecimal", new BigDecimal("2023.05"), IllegalArgumentException.class), Arguments.of("Unsupported type – Long epoch millis", Long.valueOf(1683712200000L), IllegalArgumentException.class));
    }

    private static Calendar createUtcCalendar(Instant instant) {
        Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        cal.setTime(Date.from(instant));
        return cal;
    }

    private static Calendar createCalendarWithZone(String zoneId, Instant instant) {
        Calendar cal = Calendar.getInstance(TimeZone.getTimeZone(zoneId));
        cal.setTime(Date.from(instant));
        return cal;
    }

    @Test
    void shouldReturnSameOffsetDateTimeWhenSourceIsOffsetDateTime() {
        OffsetDateTime source = OffsetDateTime.of(2023, 1, 2, 3, 4, 5, 0, ZoneOffset.UTC);
        OffsetDateTime result = BigIntegerConversions.toOffsetDateTime(source, converter);
        assertNotNull(result);
        assertEquals(source, result, "Converting an OffsetDateTime should return an equal value");
    }

    @Test
    void shouldConvertZonedDateTimeToOffsetDateTimePreservingInstant() {
        ZonedDateTime source = ZonedDateTime.of(LocalDateTime.of(2023, 5, 10, 12, 30, 15), ZoneId.of("America/New_York"));
        OffsetDateTime result = BigIntegerConversions.toOffsetDateTime(source, converter);
        assertNotNull(result);
        assertEquals(source.toInstant(), result.toInstant(), "The instant of the resulting OffsetDateTime must match the source ZonedDateTime");
        assertEquals(source.getOffset(), result.getOffset(), "The offset of the resulting OffsetDateTime must match the source zone's offset");
    }

    @Test
    void shouldConvertDateToOffsetDateTimeUsingSystemDefaultOffset() {
        Instant instant = Instant.parse("2023-03-15T08:20:30Z");
        Date source = Date.from(instant);
        OffsetDateTime result = BigIntegerConversions.toOffsetDateTime(source, converter);
        assertNotNull(result);
        assertEquals(instant, result.toInstant(), "The instant of the resulting OffsetDateTime must match the source Date");
        ZoneOffset expectedOffset = ZonedDateTime.ofInstant(instant, ZoneId.systemDefault()).getOffset();
        assertEquals(expectedOffset, result.getOffset(), "The offset should correspond to the system default zone at the given instant");
    }

    @Test
    void shouldReturnNullWhenSourceIsNull() {
        Object source = null;
        OffsetDateTime result = BigIntegerConversions.toOffsetDateTime(source, converter);
        assertNull(result, "Converting a null source should return null");
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("validConversionProvider")
    void shouldConvertVariousTypesToOffsetDateTime(String description, Object source, OffsetDateTime expected) {
        OffsetDateTime result = BigIntegerConversions.toOffsetDateTime(source, converter);
        assertNotNull(result, description + " – result must not be null");
        assertEquals(expected.toInstant(), result.toInstant(), description + " – instant should be preserved");
        assertEquals(expected.getOffset(), result.getOffset(), description + " – offset should match expected");
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("invalidConversionProvider")
    void shouldThrowForUnsupportedInputs(String description, Object source, Class<? extends Throwable> expectedException) {
        if (expectedException == NullPointerException.class && source == null) {
            OffsetDateTime result = BigIntegerConversions.toOffsetDateTime(source, converter);
            assertNull(result, description + " – null source should yield null");
        } else if (expectedException == NullPointerException.class && source != null) {
            assertThrows(expectedException, () -> BigIntegerConversions.toOffsetDateTime(source, null), description + " – should throw NullPointerException when converter is null");
        } else {
            assertThrows(expectedException, () -> BigIntegerConversions.toOffsetDateTime(source, converter), description + " – should throw " + expectedException.getSimpleName());
        }
    }
}