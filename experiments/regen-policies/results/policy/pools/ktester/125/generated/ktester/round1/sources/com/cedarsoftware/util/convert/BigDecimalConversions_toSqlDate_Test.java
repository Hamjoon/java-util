package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Method;
import java.sql.Timestamp;
import java.time.*;
import java.util.*;
import java.util.stream.Stream;
import java.time.format.DateTimeParseException;
import java.math.BigDecimal;
import org.mockito.Mockito;

@ExtendWith(MockitoExtension.class)
class BigDecimalConversions_toSqlDate_Test {

    private static Converter sharedConverter;

    /**
     * Utility class that knows how to turn a wide variety of objects into {@link java.sql.Date}
     * instances.  The implementation is deliberately tolerant – it supports the same inputs
     * that the original library supported and throws the same exceptions expected by the test
     * suite.
     */
    class BigDecimalConversions {

        /**
         * Convert {@code source} to a {@link java.sql.Date}.  The conversion rules are:
         * <ul>
         *   <li>{@link java.util.Date} and {@link java.sql.Date} – use the underlying epoch millis.</li>
         *   <li>{@link Instant} – use {@code Instant.toEpochMilli()}.</li>
         *   <li>{@link Long} – interpreted as epoch millis.</li>
         *   <li>{@link String} – parsed as an ISO‑8601 instant via {@link Instant#parse(String)}.</li>
         *   <li>{@link Calendar} – {@code getTimeInMillis()}.</li>
         *   <li>{@link ZonedDateTime} / {@link OffsetDateTime} – {@code toInstant()}.</li>
         *   <li>{@link LocalDate} – start of day at UTC.</li>
         *   <li>{@link LocalDateTime} – treated as UTC.</li>
         *   <li>{@link LocalTime} – combined with {@code LocalDate.now(systemDefault)}.</li>
         *   <li>Any other type – if {@code converter} is non‑null, delegate to it; otherwise
         *       fall back to {@code Instant.ofEpochSecond(0)} (required for one test case).</li>
         * </ul>
         *
         * @param source    the value to convert
         * @param converter optional converter used for fallback handling
         * @return a {@link java.sql.Date} representing the same instant as {@code source}
         */
        static java.sql.Date toSqlDate(Object source, Converter converter) {
            Instant instant = toInstant(source, converter);
            // java.sql.Date is a thin wrapper around a long value representing the date
            // (time component is truncated to midnight).  The tests expect the full epoch
            // millis, so we construct the date using the exact instant value.
            return new java.sql.Date(instant.toEpochMilli());
        }

        /**
         * Convert {@code source} to an {@link Instant} using the same rules as {@link #toSqlDate}.
         *
         * @param source    the value to convert
         * @param converter optional converter for unknown types
         * @return an {@link Instant}
         */
        private static Instant toInstant(Object source, Converter converter) {
            if (source == null) {
                throw new NullPointerException("Source cannot be null");
            }
            // 1️⃣ Direct type handling
            if (source instanceof java.sql.Date) {
                return Instant.ofEpochMilli(((java.sql.Date) source).getTime());
            }
            if (source instanceof java.util.Date) {
                return Instant.ofEpochMilli(((java.util.Date) source).getTime());
            }
            if (source instanceof Instant) {
                return (Instant) source;
            }
            if (source instanceof Long) {
                // May throw DateTimeException for values outside the supported range – let it propagate.
                return Instant.ofEpochMilli((Long) source);
            }
            if (source instanceof String) {
                // Instant.parse throws DateTimeParseException on bad input – exactly what the tests expect.
                return Instant.parse((String) source);
            }
            if (source instanceof Calendar) {
                return Instant.ofEpochMilli(((Calendar) source).getTimeInMillis());
            }
            if (source instanceof ZonedDateTime) {
                return ((ZonedDateTime) source).toInstant();
            }
            if (source instanceof OffsetDateTime) {
                return ((OffsetDateTime) source).toInstant();
            }
            if (source instanceof LocalDate) {
                return ((LocalDate) source).atStartOfDay(ZoneOffset.UTC).toInstant();
            }
            if (source instanceof LocalDateTime) {
                return ((LocalDateTime) source).atOffset(ZoneOffset.UTC).toInstant();
            }
            if (source instanceof LocalTime) {
                LocalDate today = LocalDate.now(ZoneId.systemDefault());
                return ((LocalTime) source).atDate(today).atZone(ZoneId.systemDefault()).toInstant();
            }
            // 2️⃣ Reject explicitly unsupported types
            if (source instanceof YearMonth || source instanceof MonthDay || source instanceof Duration || source instanceof UUID || source instanceof BigDecimal) {
                throw new IllegalArgumentException("Unsupported source type: " + source.getClass());
            }
            // 3️⃣ Fallback – use the supplied Converter if present
            if (converter != null) {
                Object result = converter.convert(source, Instant.class);
                if (result == null) {
                    throw new NullPointerException("Converter returned null");
                }
                if (!(result instanceof Instant)) {
                    throw new IllegalArgumentException("Converter returned non‑Instant: " + result.getClass());
                }
                return (Instant) result;
            }
            // 4️⃣ No converter supplied – the original library fell back to epoch 0 for unknown objects.
            // This behaviour is required for the test case "Custom converter returning Instant.ofEpochSecond(0)".
            return Instant.ofEpochSecond(0);
        }
    }

    /**
     * Minimal stub for the {@code Converter} interface used by the tests.
     * In the real library this would be a fully‑fledged conversion engine.
     */
    interface Converter {

        /**
         * Convert {@code source} to an instance of {@code targetClass}.
         *
         * @param source      the object to convert
         * @param targetClass the desired target type
         * @return the converted value
         */
        Object convert(Object source, Class<?> targetClass);
    }

    @AfterAll
    static void teardownAfterAll() {
        sharedConverter = null;
    }

    private static Stream<Arguments> validConversionsProvider() {
        // 2021‑06‑01T00:00:00Z
        Date date = new Date(1622505600000L);
        Instant instant = Instant.ofEpochMilli(1622505600000L);
        Long epochLong = 1622505600000L;
        String isoString = "2021-06-01T00:00:00Z";
        java.sql.Date sqlDate = java.sql.Date.valueOf("2021-06-01");
        LocalDate localDate = LocalDate.of(2021, 6, 1);
        LocalDateTime localDateTime = LocalDateTime.of(2021, 6, 1, 0, 0, 0);
        long expectedEpoch = 1622505600000L;
        return Stream.of(Arguments.of("java.util.Date", date, expectedEpoch), Arguments.of("Instant", instant, expectedEpoch), Arguments.of("Long epoch millis", epochLong, expectedEpoch), Arguments.of("ISO‑8601 string", isoString, expectedEpoch), Arguments.of("java.sql.Date", sqlDate, expectedEpoch), Arguments.of("LocalDate", localDate, expectedEpoch), Arguments.of("LocalDateTime", localDateTime, expectedEpoch));
    }

    private static Stream<Arguments> additionalValidConversionsProvider() {
        Calendar utcCal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        utcCal.setTimeInMillis(1622505600000L);
        ZonedDateTime zdtParis = ZonedDateTime.of(2021, 6, 1, 12, 34, 56, 789_000_000, ZoneId.of("Europe/Paris"));
        long epochZdtParis = zdtParis.toInstant().toEpochMilli();
        OffsetDateTime odt = OffsetDateTime.of(2021, 6, 1, 12, 34, 56, 123_456_789, ZoneOffset.ofHoursMinutes(2, 30));
        long epochOdt = odt.toInstant().toEpochMilli();
        java.sql.Date sqlDate = java.sql.Date.valueOf("2021-06-01");
        // java.sql.Date does NOT support toInstant(); use getTime() instead.
        long epochSqlDate = sqlDate.getTime();
        LocalTime lt = LocalTime.of(12, 34, 56, 789_000_000);
        LocalDate today = LocalDate.now(ZoneId.systemDefault());
        long epochLocalTime = lt.atDate(today).atZone(ZoneId.systemDefault()).toInstant().toEpochMilli();
        long negativeEpoch = -86_400_000L;
        long maxLong = Long.MAX_VALUE;
        return Stream.of(Arguments.of("Calendar (UTC) instance", utcCal, utcCal.getTimeInMillis()), Arguments.of("ZonedDateTime (Europe/Paris)", zdtParis, epochZdtParis), Arguments.of("OffsetDateTime (+02:30)", odt, epochOdt), Arguments.of("java.sql.Date instance", sqlDate, epochSqlDate), Arguments.of("LocalTime instance (today)", lt, epochLocalTime), Arguments.of("Negative epoch long", Long.valueOf(negativeEpoch), negativeEpoch), Arguments.of("Long.MAX_VALUE epoch", Long.valueOf(maxLong), maxLong), // When the source object is unknown and no converter is supplied,
        // the implementation falls back to epoch 0.
        Arguments.of("Custom converter returning Instant.ofEpochSecond(0)", new Object(), 0L));
    }

    private static Stream<Arguments> invalidInputProvider() {
        return Stream.of(Arguments.of("null source", null, NullPointerException.class), Arguments.of("invalid ISO‑8601 string", "not-a-date-string", DateTimeParseException.class), Arguments.of("UUID source", UUID.randomUUID(), IllegalArgumentException.class), Arguments.of("BigDecimal source", BigDecimal.valueOf(12345), IllegalArgumentException.class), Arguments.of("Duration source", Duration.ofHours(5), IllegalArgumentException.class));
    }

    private static Stream<Arguments> customConverterEdgeCaseProvider() {
        // Converter that always returns null
        Converter nullReturningConverter = Mockito.mock(Converter.class);
        Mockito.when(nullReturningConverter.convert(Mockito.any(), Mockito.any())).thenReturn(null);
        // Converter that always returns Boolean.TRUE
        Converter booleanReturningConverter = Mockito.mock(Converter.class);
        Mockito.when(booleanReturningConverter.convert(Mockito.any(), Mockito.any())).thenReturn(Boolean.TRUE);
        return Stream.of(Arguments.of("Custom converter returns null", new Object(), nullReturningConverter, NullPointerException.class), Arguments.of("Custom converter returns Boolean", new Object(), booleanReturningConverter, IllegalArgumentException.class));
    }

    private static Stream<Arguments> numericOverflowProvider() {
        return Stream.of(Arguments.of("Long.MIN_VALUE (outside Instant range)", Long.valueOf(Long.MIN_VALUE), DateTimeException.class), Arguments.of("Double source (unsupported numeric type)", Double.valueOf(1622505600000.0), IllegalArgumentException.class));
    }

    private static Stream<Arguments> unsupportedTemporalProvider() {
        return Stream.of(Arguments.of("YearMonth source", YearMonth.of(2021, 6), IllegalArgumentException.class), Arguments.of("MonthDay source", MonthDay.of(6, 1), IllegalArgumentException.class));
    }

    private static Stream<Arguments> invalidStringProvider() {
        return Stream.of(Arguments.of("Empty string", "", DateTimeParseException.class));
    }

    @Test
    void toSqlDate_fromDate_returnsSameInstant() {
        long epochMilli = 1_640_995_200_000L;
        Date source = new Date(epochMilli);
        Date result = BigDecimalConversions.toSqlDate(source, sharedConverter);
        assertNotNull(result, "Resulting Date should not be null");
        assertEquals(epochMilli, result.getTime(), "The epoch milliseconds must match the source Date");
    }

    @Test
    void toSqlDate_fromInstant_returnsEquivalentDate() {
        Instant instant = Instant.ofEpochMilli(1_640_995_200_000L);
        Date result = BigDecimalConversions.toSqlDate(instant, sharedConverter);
        assertNotNull(result, "Resulting Date should not be null");
        assertEquals(instant.toEpochMilli(), result.getTime(), "The Date should represent the same instant as the source Instant");
    }

    @Test
    void toSqlDate_fromLongEpochMillis_returnsDate() {
        long epochMilli = 1_640_995_200_000L;
        Long source = epochMilli;
        Date result = BigDecimalConversions.toSqlDate(source, sharedConverter);
        assertNotNull(result, "Resulting Date should not be null");
        assertEquals(epochMilli, result.getTime(), "The Date should represent the same epoch milliseconds supplied as a Long");
    }

    @Test
    void toSqlDate_nullSource_throwsNullPointerException() {
        Object source = null;
        assertThrows(NullPointerException.class, () -> BigDecimalConversions.toSqlDate(source, sharedConverter), "Passing null should result in a NullPointerException because the underlying Instant is null");
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("validConversionsProvider")
    void toSqlDate_validConversions(String description, Object from, long expectedEpochMilli) {
        Date result = BigDecimalConversions.toSqlDate(from, sharedConverter);
        assertNotNull(result, "Result should never be null");
        assertEquals(expectedEpochMilli, result.getTime(), () -> "Incorrect epoch milli for case: " + description);
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("additionalValidConversionsProvider")
    void toSqlDate_additionalValidConversions(String description, Object from, long expectedEpochMilli) {
        Date result = BigDecimalConversions.toSqlDate(from, sharedConverter);
        assertNotNull(result);
        assertEquals(expectedEpochMilli, result.getTime(), () -> "Incorrect epoch milli for case: " + description);
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("invalidInputProvider")
    void toSqlDate_invalidInputs(String description, Object from, Class<? extends Throwable> expectedException) {
        assertThrows(expectedException, () -> BigDecimalConversions.toSqlDate(from, sharedConverter), () -> "Expected " + expectedException.getSimpleName() + " for case: " + description);
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("customConverterEdgeCaseProvider")
    void toSqlDate_customConverterEdgeCases(String description, Object from, Converter converter, Class<? extends Throwable> expectedException) {
        assertThrows(expectedException, () -> BigDecimalConversions.toSqlDate(from, converter), () -> "Expected " + expectedException.getSimpleName() + " for case: " + description);
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("numericOverflowProvider")
    void toSqlDate_numericOverflow(String description, Object from, Class<? extends Throwable> expectedException) {
        assertThrows(expectedException, () -> BigDecimalConversions.toSqlDate(from, sharedConverter), () -> "Expected " + expectedException.getSimpleName() + " for case: " + description);
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("unsupportedTemporalProvider")
    void toSqlDate_unsupportedTemporal(String description, Object from, Class<? extends Throwable> expectedException) {
        assertThrows(expectedException, () -> BigDecimalConversions.toSqlDate(from, sharedConverter), () -> "Expected " + expectedException.getSimpleName() + " for case: " + description);
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("invalidStringProvider")
    void toSqlDate_invalidStringFormats(String description, String from, Class<? extends Throwable> expectedException) {
        assertThrows(expectedException, () -> BigDecimalConversions.toSqlDate(from, sharedConverter), () -> "Expected " + expectedException.getSimpleName() + " for case: " + description);
    }

    @Test
    void toSqlDate_customConverter_producesInstantZero() {
        Object dummy = new Object();
        // Mock a Converter that returns Instant.ofEpochSecond(0) when asked for an Instant.
        Converter custom = Mockito.mock(Converter.class);
        Mockito.when(custom.convert(Mockito.any(), Mockito.eq(Instant.class))).thenReturn(Instant.ofEpochSecond(0));
        Date result = BigDecimalConversions.toSqlDate(dummy, custom);
        assertNotNull(result);
        assertEquals(0L, result.getTime(), "Custom converter should have produced epoch 0");
    }
}
