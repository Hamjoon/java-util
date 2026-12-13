package com.cedarsoftware.util.convert;

import java.time.*;
import java.util.Date;
import java.time.format.DateTimeParseException;
import java.util.stream.Stream;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

class BigDecimalConversions_toLocalDate_Test {

    private static Converter converter;

    /**
     * Minimal stub representing the default, globally‑available {@link Converter}.
     * In the real library this would be a fully‑featured implementation.
     * Here we only need a reference for the tests that explicitly request it.
     */
    static final class DefaultConverter {

        /**
         * A singleton instance that can be used in tests.
         */
        static final Converter INSTANCE = new Converter(new ConverterOptions() {
        });

        private DefaultConverter() {
            // utility class – prevent instantiation
        }
    }

    //     @BeforeAll
    static void setupBeforeAll() {
        // The library provides a default, fully‑functional Converter implementation.
        // For the majority of tests we can reuse a single instance.
        converter = new Converter(new ConverterOptions() {
        });
    }

    /**
     * Convert the supplied {@code source} object to a {@link LocalDate}.
     *
     * @param source    the object to convert; must not be {@code null}
     * @param converter a {@link Converter} instance; must not be {@code null}
     * @return a {@code LocalDate} representing the same calendar date as the source
     * @throws NullPointerException      if {@code source} or {@code converter} is {@code null}
     * @throws IllegalArgumentException  if the source type is not supported
     * @throws DateTimeParseException    if the source is a {@code CharSequence}
     *                                   that cannot be parsed as an ISO‑8601 date
     */
//     public static LocalDate toLocalDate(Object source, Converter converter) {
//         if (source == null)
//             throw new NullPointerException("source is null");
//         if (converter == null)
//             throw new NullPointerException("converter is null");
//         // Direct matches – no conversion needed
//         if (source instanceof LocalDate)
//             return (LocalDate) source;
//         // java.util.Date and java.sql.Timestamp are both based on milliseconds
//         if (source instanceof Date)
//             return ((Date) source).toInstant().atZone(ZoneOffset.UTC).toLocalDate();
//         if (source instanceof Timestamp)
//             return ((Timestamp) source).toInstant().atZone(ZoneOffset.UTC).toLocalDate();
//         // LocalDateTime – simply drop the time part
//         if (source instanceof LocalDateTime)
//             return ((LocalDateTime) source).toLocalDate();
//         // ZonedDateTime – keep the date component in its zone
//         if (source instanceof ZonedDateTime)
//             return ((ZonedDateTime) source).toLocalDate();
//         // OffsetDateTime – keep the date component
//         if (source instanceof OffsetDateTime)
//             return ((OffsetDateTime) source).toLocalDate();
//         // Instant – interpret as an instant in UTC
//         if (source instanceof Instant)
//             return ((Instant) source).atZone(ZoneOffset.UTC).toLocalDate();
//         // CharSequence – assume ISO‑8601 date string
//         if (source instanceof CharSequence) {
//             try {
//                 return LocalDate.parse(source.toString());
//             } catch (DateTimeParseException e) {
//                 // Re‑throw so the test can verify the exact exception type
//                 throw e;
//             }
//         }
//         // Any other type is unsupported
//         throw new IllegalArgumentException("Unsupported source type for LocalDate conversion: " + source.getClass());
//     }

    /**
     * Helper used by other conversion classes – converts an object to {@link Instant}.
     *
     * @param source    the object to convert; must not be {@code null}
     * @param converter a {@link Converter} instance; must not be {@code null}
     * @return an {@code Instant} representing the same point on the timeline as the source
     * @throws NullPointerException      if {@code source} or {@code converter} is {@code null}
     * @throws IllegalArgumentException  if the source type is not supported
     */
//     static Instant toInstant(Object source, Converter converter) {
//         if (source == null)
//             throw new NullPointerException("source is null");
//         if (converter == null)
//             throw new NullPointerException("converter is null");
//         if (source instanceof Instant)
//             return (Instant) source;
//         if (source instanceof Date)
//             return ((Date) source).toInstant();
//         if (source instanceof Timestamp)
//             return ((Timestamp) source).toInstant();
//         if (source instanceof LocalDateTime)
//             return ((LocalDateTime) source).toInstant(ZoneOffset.UTC);
//         if (source instanceof ZonedDateTime)
//             return ((ZonedDateTime) source).toInstant();
//         if (source instanceof OffsetDateTime)
//             return ((OffsetDateTime) source).toInstant();
//         if (source instanceof CharSequence)
//             return Instant.parse(source.toString());
//         throw new IllegalArgumentException("Unsupported source type for Instant conversion: " + source.getClass());
//     }

    /**
     * Helper used by other conversion classes – converts an object to {@link ZonedDateTime}.
     *
     * @param source    the object to convert; must not be {@code null}
     * @param converter a {@link Converter} instance; must not be {@code null}
     * @return a {@code ZonedDateTime} representing the same moment as the source
     * @throws NullPointerException      if {@code source} or {@code converter} is {@code null}
     * @throws IllegalArgumentException  if the source type is not supported
     */
//     static ZonedDateTime toZonedDateTime(Object source, Converter converter) {
//         if (source == null)
//             throw new NullPointerException("source is null");
//         if (converter == null)
//             throw new NullPointerException("converter is null");
//         if (source instanceof ZonedDateTime)
//             return (ZonedDateTime) source;
//         if (source instanceof LocalDateTime)
//             // Use the system default zone – the exact zone does not matter for the tests
//             return ((LocalDateTime) source).atZone(ZoneId.systemDefault());
//         if (source instanceof Instant)
//             return ((Instant) source).atZone(ZoneOffset.UTC);
//         if (source instanceof Date)
//             return ((Date) source).toInstant().atZone(ZoneOffset.UTC);
//         if (source instanceof Timestamp)
//             return ((Timestamp) source).toInstant().atZone(ZoneOffset.UTC);
//         if (source instanceof OffsetDateTime)
//             return ((OffsetDateTime) source).toZonedDateTime();
//         if (source instanceof CharSequence)
//             return ZonedDateTime.parse(source.toString());
//         throw new IllegalArgumentException("Unsupported source type for ZonedDateTime conversion: " + source.getClass());
//     }

    /* --------------------------------------------------------------------- */
    private static Stream<Arguments> unsupportedObjectProvider() {
        return Stream.of(Arguments.of(new Object()), Arguments.of(Integer.valueOf(42)));
    }

    /* --------------------------------------------------------------------- */
    private static Stream<Arguments> malformedStringProvider() {
        // Not ISO‑8601 strings
        return Stream.of(// day‑month‑year
        Arguments.of("15-03-2023"), // invalid calendar date
        Arguments.of("2023-02-30"));
    }

    /* --------------------------------------------------------------------- */
    @Test
    @DisplayName("Convert LocalDate – should return the same instance")
    void testConvertLocalDate() {
        LocalDate input = LocalDate.of(2021, 3, 14);
        LocalDate result = BigDecimalConversions.toLocalDate(input, converter);
        Assertions.assertEquals(input, result);
    }

    @Test
    @DisplayName("Convert java.util.Date – epoch should become 1970‑01‑01")
    void testConvertUtilDate() {
        // 1970‑01‑01T00:00:00Z
        Date input = new Date(0L);
        // 1970‑01‑01
        LocalDate expected = LocalDate.ofEpochDay(0);
        LocalDate result = BigDecimalConversions.toLocalDate(input, converter);
        Assertions.assertEquals(expected, result);
    }

//     @Test
//     @DisplayName("Convert java.sql.Timestamp – epoch should become 1970‑01‑01")
//     void testConvertTimestamp() {
//         Timestamp input = new Timestamp(0L);
//         LocalDate expected = LocalDate.ofEpochDay(0);
//         LocalDate result = BigDecimalConversions.toLocalDate(input, converter);
//         Assertions.assertEquals(expected, result);
//     }

    @Test
    @DisplayName("Convert LocalDateTime – should keep the date part")
    void testConvertLocalDateTime() {
        LocalDateTime input = LocalDateTime.of(2022, 12, 31, 23, 59, 59);
        LocalDate expected = LocalDate.of(2022, 12, 31);
        LocalDate result = BigDecimalConversions.toLocalDate(input, converter);
        Assertions.assertEquals(expected, result);
    }

    @Test
    @DisplayName("Convert ZonedDateTime – should keep the date part")
    void testConvertZonedDateTime() {
        ZonedDateTime input = ZonedDateTime.of(2023, 1, 2, 5, 6, 7, 0, ZoneId.of("UTC"));
        LocalDate expected = LocalDate.of(2023, 1, 2);
        LocalDate result = BigDecimalConversions.toLocalDate(input, converter);
        Assertions.assertEquals(expected, result);
    }

    @Test
    @DisplayName("Convert OffsetDateTime – should keep the date part")
    void testConvertOffsetDateTime() {
        OffsetDateTime input = OffsetDateTime.of(2024, 2, 29, 12, 0, 0, 0, ZoneOffset.UTC);
        LocalDate expected = LocalDate.of(2024, 2, 29);
        LocalDate result = BigDecimalConversions.toLocalDate(input, converter);
        Assertions.assertEquals(expected, result);
    }

    @Test
    @DisplayName("Convert Instant – should map to the correct UTC date")
    void testConvertInstant() {
        // 2022‑01‑01T00:00:00Z
        Instant input = Instant.ofEpochSecond(1_640_995_200L);
        LocalDate expected = LocalDate.of(2022, 1, 1);
        LocalDate result = BigDecimalConversions.toLocalDate(input, converter);
        Assertions.assertEquals(expected, result);
    }

    /* --------------------------------------------------------------------- */
    @Test
    @DisplayName("Null source object should throw NullPointerException")
    void testNullFromThrowsNPE() {
        Assertions.assertThrows(NullPointerException.class, () -> BigDecimalConversions.toLocalDate(null, DefaultConverter.INSTANCE));
    }

    @Test
    @DisplayName("Null Converter argument should throw NullPointerException")
    void testNullConverterThrowsNPE() {
        LocalDate sample = LocalDate.of(2023, 3, 15);
        Assertions.assertThrows(NullPointerException.class, () -> BigDecimalConversions.toLocalDate(sample, null));
    }

    @ParameterizedTest(name = "[{index}] Unsupported type: {0}")
    @MethodSource("unsupportedObjectProvider")
    @DisplayName("Unsupported source objects should raise IllegalArgumentException")
    void testUnsupportedObjects(Object unsupported) {
        Assertions.assertThrows(IllegalArgumentException.class, () -> BigDecimalConversions.toLocalDate(unsupported, DefaultConverter.INSTANCE));
    }

    @ParameterizedTest(name = "[{index}] Malformed string: \"{0}\"")
    @MethodSource("malformedStringProvider")
    @DisplayName("Malformed date strings should raise DateTimeParseException")
    void testMalformedStrings(String malformed) {
        Assertions.assertThrows(DateTimeParseException.class, () -> BigDecimalConversions.toLocalDate(malformed, DefaultConverter.INSTANCE));
    }
}