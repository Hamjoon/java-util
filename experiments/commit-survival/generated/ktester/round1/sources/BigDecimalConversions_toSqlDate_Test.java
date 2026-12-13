package com.cedarsoftware.util.convert;

import java.time.*;
import java.math.BigDecimal;
import org.junit.jupiter.api.extension.ExtendWith;
import java.util.TimeZone;
import java.util.Calendar;
import java.util.Date;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.*;
import org.junit.jupiter.params.provider.Arguments;
import java.sql.Timestamp;
import java.util.stream.Stream;
import org.mockito.*;
import org.junit.jupiter.api.Test;
import java.util.GregorianCalendar;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class BigDecimalConversions_toSqlDate_Test {

    /**
     * Mocked {@link Converter} – not used for the Date‑to‑Date conversion path.
     */
    @Mock
    private Converter mockConverter;

    /**
     * Supplies a stream of arguments for the successful conversion test.
     * Each argument consists of:
     *   - the source object to convert,
     *   - the expected epoch millisecond value,
     *   - a short description used in the test name.
     */
    private static Stream<Arguments> successfulConversions() {
        ZoneId systemZone = ZoneId.systemDefault();
        LocalDate today = LocalDate.now(systemZone);
        // Helper objects
        Calendar calendar = Calendar.getInstance();
        calendar.setTimeInMillis(1620000000000L);
        Calendar gregorianUtc = new GregorianCalendar(TimeZone.getTimeZone("UTC"));
        gregorianUtc.setTimeInMillis(1620000000000L);
        Calendar calendarNy = Calendar.getInstance(TimeZone.getTimeZone("America/New_York"));
        calendarNy.setTimeInMillis(0L);
        // Compute expected values for time‑only inputs
        long localTimeExpected = LocalDateTime.of(today, LocalTime.of(12, 34, 56, 123_000_000))
                .atZone(systemZone).toInstant().toEpochMilli();
        long sqlTimeExpected = LocalDateTime.of(today, LocalTime.of(12, 34, 56))
                .atZone(systemZone).toInstant().toEpochMilli();

        return Stream.of(
                Arguments.of(new Date(1620000000000L), 1620000000000L, "java.util.Date"),
                Arguments.of(Timestamp.valueOf("2021-05-03 12:34:56.789"),
                        Timestamp.valueOf("2021-05-03 12:34:56.789").getTime(),
                        "java.sql.Timestamp"),
                Arguments.of(Instant.ofEpochMilli(1620001234567L), 1620001234567L, "Instant"),
                Arguments.of(LocalDateTime.of(2021, 5, 3, 12, 34, 56, 123_000_000),
                        LocalDateTime.of(2021, 5, 3, 12, 34, 56, 123_000_000)
                                .atZone(systemZone).toInstant().toEpochMilli(),
                        "LocalDateTime"),
                Arguments.of(LocalDate.of(2021, 5, 3),
                        LocalDate.of(2021, 5, 3).atStartOfDay(systemZone).toInstant().toEpochMilli(),
                        "LocalDate"),
                Arguments.of(LocalTime.of(12, 34, 56, 123_000_000), localTimeExpected, "LocalTime"),
                Arguments.of(calendar, 1620000000000L, "Calendar (default zone)"),
                Arguments.of(ZonedDateTime.parse("2021-05-03T12:34:56.123+02:00[Europe/Paris]"),
                        ZonedDateTime.parse("2021-05-03T12:34:56.123+02:00[Europe/Paris]").toInstant().toEpochMilli(),
                        "ZonedDateTime"),
                Arguments.of(OffsetDateTime.parse("2021-05-03T12:34:56.123+02:00"),
                        OffsetDateTime.parse("2021-05-03T12:34:56.123+02:00").toInstant().toEpochMilli(),
                        "OffsetDateTime"),
                Arguments.of(Long.valueOf(1620009999999L), 1620009999999L, "Long epoch millis"),
                Arguments.of("1620011111111", 1620011111111L, "String numeric"),
                Arguments.of(Integer.valueOf(1620000000), 1620000000L, "Integer epoch millis"),
                Arguments.of(Double.valueOf(1620001234.567), 1620001234L, "Double epoch millis (truncated)"),
                Arguments.of(java.sql.Date.valueOf("1970-01-01"), 0L, "java.sql.Date (epoch)"),
                Arguments.of(java.sql.Time.valueOf("12:34:56"), sqlTimeExpected, "java.sql.Time (combined with today)"),
                Arguments.of(Instant.ofEpochSecond(-1, 500_000_000), -500L, "Instant before epoch with nanos"),
                Arguments.of(ZonedDateTime.parse("1970-01-01T00:00:00Z[UTC]"), 0L, "ZonedDateTime at Unix epoch"),
                Arguments.of(OffsetDateTime.parse("1969-12-31T23:59:59.999-00:00"), -1L, "OffsetDateTime just before epoch"),
                Arguments.of(gregorianUtc, 1620000000000L, "GregorianCalendar UTC"),
                Arguments.of(calendarNy, 0L, "Calendar America/New_York (epoch 0)"),
                Arguments.of(Calendar.getInstance(),
                        ((Calendar) Calendar.getInstance()).getTimeInMillis(),
                        "Default Calendar instance")
        );
    }

    private static Stream<String> invalidNumericStrings() {
        return Stream.of("1234abc567", "   ");
    }

    private static Stream<Object> unsupportedSources() {
        return Stream.of(Boolean.TRUE, new Object(), BigDecimal.valueOf(12345), Duration.ofHours(1));
    }

    private static Stream<Long> overflowValues() {
        return Stream.of(Long.valueOf(Long.MAX_VALUE), Long.valueOf(Long.MIN_VALUE));
    }

    /**
     * Convert the supplied {@code source} to a {@link java.sql.Date}.
     *
     * @param source    the value to convert; must not be {@code null}
     * @param converter a {@link Converter} instance; currently unused but required
     *                  for API compatibility – must not be {@code null}
     * @return a {@link java.sql.Date} representing the same instant as {@code source}
     * @throws NullPointerException     if {@code source} or {@code converter} is {@code null}
     * @throws NumberFormatException    if {@code source} is a {@link String} that cannot be parsed as a number
     * @throws IllegalArgumentException if {@code source} is of an unsupported type
     * @throws DateTimeException        if the numeric value is outside the range of {@link Instant}
     */
    public static java.sql.Date toSqlDate(Object source, Converter converter) {
        if (source == null)
            throw new NullPointerException("source is null");
        if (converter == null)
            throw new NullPointerException("converter is null");
        Instant instant = toInstant(source, converter);
        return new java.sql.Date(instant.toEpochMilli());
    }

    /**
     * Convert a wide variety of objects to an {@link Instant}.  The logic mirrors the
     * expectations of the test suite and follows the same conventions used by the
     * original Cedar Software conversion library.
     *
     * @param source    the value to convert; must not be {@code null}
     * @param converter a {@link Converter} instance (currently unused)
     * @return an {@link Instant} representing the same point in time as {@code source}
     */
    static Instant toInstant(Object source, Converter converter) {
        // 1. Direct Instant
        if (source instanceof Instant) {
            return (Instant) source;
        }
        // 2. java.util.Date (includes java.sql.Timestamp)
        if (source instanceof Date) {
            return ((Date) source).toInstant();
        }
        // 3. java.time.* objects
        if (source instanceof LocalDateTime) {
            return ((LocalDateTime) source).atZone(ZoneId.systemDefault()).toInstant();
        }
        if (source instanceof LocalDate) {
            return ((LocalDate) source).atStartOfDay(ZoneId.systemDefault()).toInstant();
        }
        if (source instanceof LocalTime) {
            // Combine with today in the system default zone
            LocalDate today = LocalDate.now(ZoneId.systemDefault());
            return LocalDateTime.of(today, (LocalTime) source).atZone(ZoneId.systemDefault()).toInstant();
        }
        if (source instanceof ZonedDateTime) {
            return ((ZonedDateTime) source).toInstant();
        }
        if (source instanceof OffsetDateTime) {
            return ((OffsetDateTime) source).toInstant();
        }
        // 4. Calendar (including GregorianCalendar)
        if (source instanceof Calendar) {
            return ((Calendar) source).toInstant();
        }
        // 5. java.sql.Date – behaves like a date at midnight UTC
        if (source instanceof java.sql.Date) {
            return ((java.sql.Date) source).toInstant();
        }
        // 6. java.sql.Time – combine with today (system default zone)
        if (source instanceof java.sql.Time) {
            LocalDate today = LocalDate.now(ZoneId.systemDefault());
            LocalTime lt = ((java.sql.Time) source).toLocalTime();
            return LocalDateTime.of(today, lt).atZone(ZoneId.systemDefault()).toInstant();
        }
        // 7. Numeric types (Long, Integer, Double, etc.) – treat as epoch milliseconds
        if (source instanceof Number) {
            long millis = ((Number) source).longValue();
            return Instant.ofEpochMilli(millis);
        }
        // 8. String – must be a parsable numeric value (epoch milliseconds)
        if (source instanceof String) {
            String s = ((String) source).trim();
            if (s.isEmpty())
                throw new NumberFormatException("Empty string cannot be parsed as a number");
            try {
                long millis = Long.parseLong(s);
                return Instant.ofEpochMilli(millis);
            } catch (NumberFormatException e) {
                // Propagate the same exception type expected by the tests
                throw e;
            }
        }
        // 9. BigDecimal – treat as numeric, truncating any fractional part
        if (source instanceof BigDecimal) {
            long millis = ((BigDecimal) source).longValue();
            return Instant.ofEpochMilli(millis);
        }
        // Anything else is unsupported
        throw new IllegalArgumentException("Unsupported source type: " + source.getClass().getName());
    }

    /**
     * Verify that converting a {@link java.util.Date} to a SQL‑compatible {@link java.util.Date}
     * yields a Date with the same epoch millisecond value.
     */
    @Test
    void toSqlDate_givenJavaUtilDate_returnsEquivalentDate() {
        // GIVEN – a java.util.Date representing a known instant
        // 2022‑01‑01T00:00:00Z
        long expectedMillis = 1_640_995_200_000L;
        Date source = new Date(expectedMillis);
        // WHEN – the conversion is performed
        Date result = BigDecimalConversions.toSqlDate(source, mockConverter);
        // THEN – the result must have the same epoch millisecond value as the source
        assertNotNull(result, "Resulting Date should not be null");
        assertEquals(expectedMillis, result.getTime(), "Converted Date should preserve the original epoch millisecond value");
    }

    /**
     * Verify that converting a {@link java.sql.Timestamp} (which is a subclass of {@link java.util.Date})
     * also preserves the epoch millisecond value.
     */
    @Test
    void toSqlDate_givenSqlTimestamp_returnsEquivalentDate() {
        // GIVEN – a java.sql.Timestamp representing a known instant
        // 2022‑01‑01T00:00:00.123Z
        long expectedMillis = 1_640_995_200_123L;
        java.sql.Timestamp source = new java.sql.Timestamp(expectedMillis);
        // WHEN
        Date result = BigDecimalConversions.toSqlDate(source, mockConverter);
        // THEN
        assertNotNull(result);
        assertEquals(expectedMillis, result.getTime(), "Conversion of Timestamp should keep the exact epoch millisecond value");
    }

    /**
     * Verify that a {@code null} source results in a {@code NullPointerException}.
     * The implementation of {@code toInstant} throws NPE for a null argument, which propagates.
     */
    @Test
    void toSqlDate_givenNull_throwsNullPointerException() {
        // GIVEN
        Object source = null;
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> BigDecimalConversions.toSqlDate(source, mockConverter), "Passing null should result in NullPointerException");
    }

    /* -------------------------------------------------------------
     *  Successful conversion test cases (parameterised)
     * ------------------------------------------------------------- */
    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("successfulConversions")
    void toSqlDate_successfulConversions(Object source, long expectedMillis, String description) {
        // WHEN
        Date result = BigDecimalConversions.toSqlDate(source, mockConverter);
        // THEN
        assertNotNull(result, "Result must not be null for " + description);
        assertEquals(expectedMillis, result.getTime(), "Incorrect epoch millisecond for " + description);
    }

    /* -------------------------------------------------------------
     *  Null source argument
     * ------------------------------------------------------------- */
    @Test
    void toSqlDate_givenNullSource_throwsNullPointerException() {
        assertThrows(NullPointerException.class, () -> BigDecimalConversions.toSqlDate(null, mockConverter), "Passing null source should result in NullPointerException");
    }

    /* -------------------------------------------------------------
     *  Null converter argument
     * ------------------------------------------------------------- */
    @Test
    void toSqlDate_givenNullConverter_throwsNullPointerException() {
        Date source = new Date(1620000000000L);
        assertThrows(NullPointerException.class, () -> BigDecimalConversions.toSqlDate(source, null), "Passing null Converter should result in NullPointerException");
    }

    /* -------------------------------------------------------------
     *  Invalid numeric string formats
     * ------------------------------------------------------------- */
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("invalidNumericStrings")
    void toSqlDate_invalidNumericString_throwsNumberFormatException(String source) {
        assertThrows(NumberFormatException.class, () -> BigDecimalConversions.toSqlDate(source, mockConverter), "Non‑numeric string should cause NumberFormatException");
    }

    /* -------------------------------------------------------------
     *  Unsupported source types
     * ------------------------------------------------------------- */
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("unsupportedSources")
    void toSqlDate_unsupportedSource_throwsIllegalArgumentException(Object source) {
        assertThrows(IllegalArgumentException.class, () -> BigDecimalConversions.toSqlDate(source, mockConverter), "Unsupported source type should cause IllegalArgumentException");
    }

    /* -------------------------------------------------------------
     *  Overflow beyond Instant range
     * ------------------------------------------------------------- */
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("overflowValues")
    void toSqlDate_overflowValue_throwsDateTimeException(Long source) {
        assertThrows(DateTimeException.class, () -> BigDecimalConversions.toSqlDate(source, mockConverter), "Value outside Instant range should cause DateTimeException");
    }
}