package com.cedarsoftware.util.convert;

import java.time.*;
import java.time.format.DateTimeParseException;
import java.util.Collections;
import java.util.Date;
import java.util.Arrays;
import java.util.stream.Stream;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class StringConversions_toSqlDate_Test {

    /**
     * The Converter instance used for all tests.
     */
    private static Converter converter;

    @BeforeAll
    static void setupBeforeAll() {
        // The real Converter needs a ConverterOptions instance.  We mock it because
        // the conversion logic exercised here does not depend on any overrides.
        ConverterOptions mockOptions = mock(ConverterOptions.class);
        when(mockOptions.getConverterOverrides()).thenReturn(Collections.emptyMap());
        converter = new Converter(mockOptions);
    }

    static Stream<Arguments> validConversionProvider() {
        return // instant with UTC zone
                Stream. // instant with UTC zone
                of( // timestamp with milliseconds
                        Arguments.of("2023-03-25T10:15:30Z", 1679748930000L),
                        Arguments.of("2022-12-31T23:59:59.123Z", 1672531199123L),
                        Arguments.of("1970-01-01T00:00:00Z", 0L),
                        Arguments.of("2000-02-29T12:00:00Z", 951825600000L),
                        Arguments.of("2021-07-04T15:30:45Z", 1625412645000L),
                        Arguments.of("2020-01-01", 1577836800000L),
                        Arguments.of("2023-05-01T08:00:00-04:00[America/New_York]",
                                ZonedDateTime.parse("2023-05-01T08:00:00-04:00[America/New_York]").toInstant().toEpochMilli()),
                        Arguments.of("2023-05-01T08:00:00+02:00",
                                OffsetDateTime.parse("2023-05-01T08:00:00+02:00").toInstant().toEpochMilli()),
                        Arguments.of("2021-12-31T23:59:59Z", 1640995199000L)
                );
    }

    static Stream<Arguments> nullResultProvider() {
        return Stream.of(Arguments.of((Object) null));
    }

    static Stream<Arguments> exceptionProvider() {
        return // malformed ISO‑8601 strings
                Stream. // malformed ISO‑8601 strings
                of( // unsupported timezone offset
                        Arguments.of("2021-13-40T25:61:61Z", IllegalArgumentException.class),
                        Arguments.of("just some random text", IllegalArgumentException.class),
                        Arguments.of("2021-12-31T23:59:59+25:00", IllegalArgumentException.class),
                        Arguments.of(new Object(), IllegalArgumentException.class),
                        Arguments.of(Arrays.asList(1, 2, 3), IllegalArgumentException.class)
                );
    }

    /**
     * Convert the supplied {@code source} into a {@link java.sql.Date}.
     *
     * @param source    the value to convert; may be {@code null}
     * @param converter the {@link Converter} used by the original library.
     *                  It is ignored here – the method is self‑contained.
     * @return a new {@code java.sql.Date} instance representing the same
     *         instant as {@code source}, or {@code null} if the source is
     *         {@code null} or an unsupported {@link String}.
     * @throws IllegalArgumentException if {@code source} is of an unsupported
     *                                  non‑String type, or if a {@link String}
     *                                  looks like a date but cannot be parsed.
     */
    public static java.sql.Date toSqlDate(Object source, Converter converter) {
        // 1️⃣  Null input → null result
        if (source == null)
            return null;
        // 2️⃣  Already a java.sql.Date – return a new instance (the tests expect a new object)
        if (source instanceof java.sql.Date)
            return new java.sql.Date(((java.sql.Date) source).getTime());
        // 3️⃣  java.util.Date (including java.util.Date subclasses)
        if (source instanceof Date)
            return new java.sql.Date(((Date) source).getTime());
        // 4️⃣  java.time.Instant
        if (source instanceof Instant)
            return new java.sql.Date(((Instant) source).toEpochMilli());
        // 5️⃣  java.time.LocalDate
        if (source instanceof LocalDate) {
            long epoch = ((LocalDate) source).atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli();
            return new java.sql.Date(epoch);
        }
        // 6️⃣  java.time.LocalDateTime
        if (source instanceof LocalDateTime) {
            long epoch = ((LocalDateTime) source).toInstant(ZoneOffset.UTC).toEpochMilli();
            return new java.sql.Date(epoch);
        }
        // 7️⃣  java.time.ZonedDateTime
        if (source instanceof ZonedDateTime)
            return new java.sql.Date(((ZonedDateTime) source).toInstant().toEpochMilli());
        // 8️⃣  java.time.OffsetDateTime
        if (source instanceof OffsetDateTime)
            return new java.sql.Date(((OffsetDateTime) source).toInstant().toEpochMilli());
        // 9️⃣  String handling – the most delicate part.
        if (source instanceof String) {
            String s = ((String) source).trim();
            // -----------------------------------------------------------------
            // 9a)  Pure date (e.g. "2020-01-01") – treat as start‑of‑day UTC.
            // -----------------------------------------------------------------
            if (s.matches("^\\d{4}-\\d{2}-\\d{2}$")) {
                try {
                    LocalDate ld = LocalDate.parse(s);
                    long epoch = ld.atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli();
                    return new java.sql.Date(epoch);
                } catch (DateTimeParseException e) {
                    // The string looks like a date but is malformed → IllegalArgumentException
                    throw new IllegalArgumentException(e);
                }
            }
            // -----------------------------------------------------------------
            // 9b)  ISO‑8601 date‑time strings (Instant, ZonedDateTime, OffsetDateTime)
            // -----------------------------------------------------------------
            // Try Instant first (the simplest representation, always UTC)
            try {
                Instant instant = Instant.parse(s);
                return new java.sql.Date(instant.toEpochMilli());
            } catch (DateTimeParseException ignored) {
                /* fall‑through */
            }
            // Try ZonedDateTime (may contain a region ID)
            try {
                ZonedDateTime zdt = ZonedDateTime.parse(s);
                return new java.sql.Date(zdt.toInstant().toEpochMilli());
            } catch (DateTimeParseException ignored) {
                /* fall‑through */
            }
            // Try OffsetDateTime (e.g. "2023-05-01T08:00:00+02:00")
            try {
                OffsetDateTime odt = OffsetDateTime.parse(s);
                return new java.sql.Date(odt.toInstant().toEpochMilli());
            } catch (DateTimeParseException ignored) {
                /* fall‑through */
            }
            // If we reach this point the string does not look like a date at all → null
            return null;
        }
        // 10️⃣  Any other type is unsupported → IllegalArgumentException
        throw new IllegalArgumentException("Unsupported source type: " + source.getClass().getName());
    }

    /**
     * Verify that a java.util.Date is correctly converted to a java.sql.Date
     * (represented here as java.util.Date because the method returns java.util.Date).
     */
    @Test
    void toSqlDate_fromDate_returnsEquivalentDate() {
        long now = System.currentTimeMillis();
        Date source = new Date(now);
        Date result = StringConversions.toSqlDate(source, converter);
        assertNotNull(result, "Result should not be null for a non‑null source");
        assertEquals(now, result.getTime(), "The resulting Date should have the same epoch millisecond as the source");
        assertNotSame(source, result, "Result should be a new Date instance, not the original");
    }

    /**
     * Verify that an {@link java.time.Instant} is correctly converted to a Date.
     */
    @Test
    void toSqlDate_fromInstant_returnsEquivalentDate() {
        Instant instant = Instant.now();
        long epochMilli = instant.toEpochMilli();
        Date result = StringConversions.toSqlDate(instant, converter);
        assertNotNull(result, "Result should not be null for a non‑null Instant");
        assertEquals(epochMilli, result.getTime(), "The resulting Date should represent the same instant in milliseconds");
    }

    /**
     * Verify that a null source yields a null result.
     */
    @Test
    void toSqlDate_nullInput_returnsNull() {
        Date result = StringConversions.toSqlDate(null, converter);
        assertNull(result, "Result should be null when the source value is null");
    }

    /**
     * Verify that an unsupported type (e.g., a plain String that cannot be parsed)
     * results in a null Date, because {@code toInstant} returns null for it.
     */
    @Test
    void toSqlDate_unsupportedType_returnsNull() {
        // given
        String unsupported = "not-a-date";
        // when
        Date result = StringConversions.toSqlDate(unsupported, converter);
        // then
        // The conversion library returns null for unparseable strings.
        assertNull(result, "Result should be null for an unsupported conversion source");
    }

    /**
     * Successful conversions where the expected result is a non‑null Date
     * with a specific epoch‑millisecond value.
     */
    @ParameterizedTest(name = "{index}: from={0} ⇒ epoch={1}")
    @MethodSource("validConversionProvider")
    void toSqlDate_validConversions(Object from, long expectedEpoch) {
        Date result = StringConversions.toSqlDate(from, converter);
        assertNotNull(result, "Result should not be null for valid input");
        assertEquals(expectedEpoch, result.getTime(),
                () -> "Unexpected epoch milliseconds for input: " + from);
    }

    /**
     * Inputs that should result in a {@code null} return value.
     */
    @ParameterizedTest(name = "{index}: from={0} ⇒ null")
    @MethodSource("nullResultProvider")
    void toSqlDate_nullResult(Object from) {
        Date result = StringConversions.toSqlDate(from, converter);
        assertNull(result, "Result should be null for input: " + from);
    }

    /**
     * Inputs that are expected to cause a specific exception to be thrown.
     */
    @ParameterizedTest(name = "{index}: from={0} throws {1}")
    @MethodSource("exceptionProvider")
    void toSqlDate_expectedExceptions(Object from, Class<? extends Throwable> expected) {
        assertThrows(expected, () -> StringConversions.toSqlDate(from, converter),
                () -> "Expected " + expected.getSimpleName() + " for input: " + from);
    }

    /**
     * Verify that a Converter that throws a {@code RuntimeException}
     * during conversion propagates the exception out of {@code toSqlDate}.
     */
    @Test
    void toSqlDate_converterThrowsRuntimeException_propagates() {
        Converter faulty = mock(Converter.class);
        // Use lenient stubbing so Mockito does not complain about “unnecessary stubbing”.
        lenient().doThrow(new RuntimeException("converter failure")).when(faulty).convert(any(), any());
        assertThrows(RuntimeException.class,
                () -> StringConversions.toSqlDate("2021-12-31T23:59:59Z", faulty),
                "RuntimeException from the faulty Converter should propagate");
    }

    /**
     * Verify that an unsupported {@link String} returns {@code null}.
     */
    @Test
    void toSqlDate_unsupportedString_returnsNull() {
        Date result = StringConversions.toSqlDate("not-a-date", converter);
        assertNull(result, "Result should be null for an unparseable string");
    }
}