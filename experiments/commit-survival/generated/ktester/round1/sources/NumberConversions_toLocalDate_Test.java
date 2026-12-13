package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.time.*;
import java.util.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.math.BigInteger;
import java.sql.Timestamp;
import java.time.format.DateTimeParseException;
import java.util.stream.Stream;

class NumberConversions_toLocalDate_Test {

    private Converter converter;

    /**
     * Simple holder for method‑source arguments.
     */
    private static final class ArgumentsHolder {

        final Object input;

        // either LocalDate or Class<? extends Throwable>
        final Object expected;

        final String description;

        ArgumentsHolder(Object input, Object expected, String description) {
            this.input = input;
            this.expected = expected;
            this.description = description;
        }

        // Convenience constructor for the valid‑conversion cases where expected is a LocalDate
        ArgumentsHolder(Object input, LocalDate expected, String description) {
            this(input, (Object) expected, description);
        }

        // Convenience constructor for exception‑expectation cases
        ArgumentsHolder(Object input, Class<? extends Throwable> expectedException, String description) {
            this(input, (Object) expectedException, description);
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // The Converter class requires a ConverterOptions instance.
        // Using a freshly created options object provides the default configuration.
//         converter = new Converter(new ConverterOptions());
    }

    @AfterEach
    void teardownAfterEach() {
        // Nothing to clean up for the stateless Converter
        converter = null;
    }

    // -----------------------------------------------------------------
    private static Stream<ArgumentsHolder> validConversionProvider() {
        return Stream.of(new ArgumentsHolder(ZonedDateTime.of(2023, 5, 10, 14, 30, 0, 0, ZoneId.of("America/New_York")), LocalDate.of(2023, 5, 10), "ZonedDateTime with America/New_York zone"), new ArgumentsHolder(LocalDateTime.of(2022, 12, 31, 23, 59, 59), LocalDate.of(2022, 12, 31), "LocalDateTime at end of year"), new ArgumentsHolder(Instant.parse("2021-03-15T00:00:00Z"), LocalDate.of(2021, 3, 15), "Instant interpreted in system default zone"), new ArgumentsHolder(new Date(0L), LocalDate.of(1970, 1, 1), "java.util.Date epoch start"), new ArgumentsHolder(createUtcCalendar(1622505600000L), LocalDate.of(2021, 6, 1), "Calendar in UTC"), new ArgumentsHolder(Timestamp.valueOf("2020-02-29 12:34:56"), LocalDate.of(2020, 2, 29), "SQL Timestamp on a leap day"), new ArgumentsHolder(LocalDate.of(2019, 7, 4), LocalDate.of(2019, 7, 4), "LocalDate should stay unchanged"), new ArgumentsHolder(Long.valueOf(1609459200000L), LocalDate.of(2021, 1, 1), "Long epoch‑millis"), new ArgumentsHolder("2023-04-15", LocalDate.of(2023, 4, 15), "ISO‑8601 date string"));
    }

    // -----------------------------------------------------------------
    private static Stream<ArgumentsHolder> nullInputProvider() {
        return Stream.of(new ArgumentsHolder(null, NullPointerException.class, "Null source object should cause NPE"), new ArgumentsHolder(ZonedDateTime.of(2023, 5, 10, 14, 30, 0, 0, ZoneId.of("UTC")), NullPointerException.class, "Null converter argument should cause NPE"));
    }

    // -----------------------------------------------------------------
    private static Stream<ArgumentsHolder> unsupportedSourceProvider() {
        return Stream.of(new ArgumentsHolder(new Object(), IllegalArgumentException.class, "Arbitrary Object should be unsupported"), new ArgumentsHolder(Boolean.TRUE, IllegalArgumentException.class, "Boolean value should be unsupported"), new ArgumentsHolder(LocalTime.of(12, 30, 45), IllegalArgumentException.class, "LocalTime lacks date component"));
    }

    // -----------------------------------------------------------------
    private static Stream<ArgumentsHolder> invalidStringProvider() {
        return Stream.of(new ArgumentsHolder("2023-02-30", DateTimeParseException.class, "Non‑existent calendar date"), new ArgumentsHolder("not-a-date", DateTimeParseException.class, "Completely unparsable string"));
    }

    // -----------------------------------------------------------------
    private static Stream<ArgumentsHolder> numericOutOfRangeProvider() {
        return Stream.of(new ArgumentsHolder(new BigInteger("9223372036854775808"), IllegalArgumentException.class, "BigInteger exceeding signed 64‑bit range"), new ArgumentsHolder(Double.NaN, IllegalArgumentException.class, "NaN cannot be interpreted as epoch milliseconds"));
    }

    /**
     * Creates a UTC {@link Calendar} set to the supplied epoch‑millis.
     */
    private static Calendar createUtcCalendar(long epochMilli) {
        Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        cal.setTimeInMillis(epochMilli);
        return cal;
    }

    @Test
    void toLocalDate_fromLocalDate_returnsSameDate() {
        LocalDate expected = LocalDate.of(2023, Month.MAY, 10);
        LocalDate result = NumberConversions.toLocalDate(expected, converter);
        assertEquals(expected, result);
    }

    @Test
    void toLocalDate_fromLocalDateTime_stripsTime() {
        LocalDateTime ldt = LocalDateTime.of(2023, Month.MAY, 10, 15, 30, 45);
        LocalDate expected = ldt.toLocalDate();
        LocalDate result = NumberConversions.toLocalDate(ldt, converter);
        assertEquals(expected, result);
    }

    @Test
    void toLocalDate_fromZonedDateTime_stripsZoneAndTime() {
        ZonedDateTime zdt = ZonedDateTime.of(2023, 5, 10, 23, 59, 59, 0, ZoneId.of("America/New_York"));
        LocalDate expected = zdt.toLocalDate();
        LocalDate result = NumberConversions.toLocalDate(zdt, converter);
        assertEquals(expected, result);
    }

    @Test
    void toLocalDate_fromInstant_stripsTime() {
        Instant instant = Instant.parse("2023-05-10T12:34:56Z");
        LocalDate expected = instant.atZone(ZoneId.systemDefault()).toLocalDate();
        LocalDate result = NumberConversions.toLocalDate(instant, converter);
        assertEquals(expected, result);
    }

    @Test
    void toLocalDate_fromDate_stripsTime() {
        Date date = Date.from(Instant.parse("2023-05-10T00:00:00Z"));
        LocalDate expected = date.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
        LocalDate result = NumberConversions.toLocalDate(date, converter);
        assertEquals(expected, result);
    }

    @Test
    void toLocalDate_fromSqlTimestamp_stripsNanos() {
        Timestamp ts = Timestamp.valueOf("2023-05-10 15:45:30.123456789");
        LocalDate expected = ts.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
        LocalDate result = NumberConversions.toLocalDate(ts, converter);
        assertEquals(expected, result);
    }

    @Test
    void toLocalDate_fromCalendar_stripsTime() {
        Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        cal.set(2023, Calendar.MAY, 10, 8, 15, 0);
        cal.set(Calendar.MILLISECOND, 0);
        LocalDate expected = cal.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
        LocalDate result = NumberConversions.toLocalDate(cal, converter);
        assertEquals(expected, result);
    }

    @Test
    void toLocalDate_fromNull_returnsNull() {
        assertNull(NumberConversions.toLocalDate(null, converter));
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("validConversionProvider")
    void toLocalDate_validConversions(ArgumentsHolder holder) {
        LocalDate result = NumberConversions.toLocalDate(holder.input, converter);
        assertEquals(holder.expected, result, () -> "Conversion of " + holder.input + " did not yield the expected LocalDate");
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("nullInputProvider")
    void toLocalDate_nullHandling(ArgumentsHolder holder) {
        Object from = holder.input;
        Converter conv = (holder.expected == NullPointerException.class) ? null : converter;
        assertThrows(NullPointerException.class, () -> NumberConversions.toLocalDate(from, conv), holder.description);
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("unsupportedSourceProvider")
    void toLocalDate_unsupportedSources(ArgumentsHolder holder) {
        assertThrows(IllegalArgumentException.class, () -> NumberConversions.toLocalDate(holder.input, converter), holder.description);
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("invalidStringProvider")
    void toLocalDate_invalidStrings(ArgumentsHolder holder) {
        assertThrows(DateTimeParseException.class, () -> NumberConversions.toLocalDate(holder.input, converter), holder.description);
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("numericOutOfRangeProvider")
    void toLocalDate_numericOutOfRange(ArgumentsHolder holder) {
        assertThrows(IllegalArgumentException.class, () -> NumberConversions.toLocalDate(holder.input, converter), holder.description);
    }
}