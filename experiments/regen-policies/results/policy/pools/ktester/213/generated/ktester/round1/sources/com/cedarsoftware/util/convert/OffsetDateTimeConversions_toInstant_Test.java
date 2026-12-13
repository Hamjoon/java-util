package com.cedarsoftware.util.convert;

import java.math.BigDecimal;

// @ExtendWith(MockitoExtension.class)
class OffsetDateTimeConversions_toInstant_Test {

    /**
     * The {@link Converter} instance required by the static conversion methods.
     */
    private Converter converter;

//     @BeforeEach
    void setupBeforeEach() {
        // No special configuration needed – the conversion does not depend on the Converter.
        converter = null;
    }

//     @AfterEach
    void teardownAfterEach() {
        converter = null;
    }

    /**
     * Provider for all successful conversions.
     */
//     private static Stream<Arguments> validConversionProvider() {
//         return // Simple positive offset
//         Stream.// Simple positive offset
//         of(// UTC – no offset
//         arguments(OffsetDateTime.of(2023, 5, 15, 10, 30, 45, 123_000_000, ZoneOffset.ofHours(2)), null, OffsetDateTime.of(2023, 5, 15, 10, 30, 45, 123_000_000, ZoneOffset.ofHours(2)).toInstant()), // Negative offset with nanoseconds
//         arguments(OffsetDateTime.of(1970, 1, 1, 0, 0, 0, 0, ZoneOffset.UTC), null, OffsetDateTime.of(1970, 1, 1, 0, 0, 0, 0, ZoneOffset.UTC).toInstant()), // Maximum positive offset (+18:00)
//         arguments(OffsetDateTime.of(2000, 2, 29, 23, 59, 59, 999_999_999, ZoneOffset.ofHoursMinutes(-5, -30)), null, OffsetDateTime.of(2000, 2, 29, 23, 59, 59, 999_999_999, ZoneOffset.ofHoursMinutes(-5, -30)).toInstant()), // Maximum negative offset (‑18:00)
//         arguments(OffsetDateTime.of(2023, 1, 1, 0, 0, 0, 0, ZoneOffset.ofHours(18)), null, OffsetDateTime.of(2023, 1, 1, 0, 0, 0, 0, ZoneOffset.ofHours(18)).toInstant()), // Pre‑epoch UTC with nanoseconds
//         arguments(OffsetDateTime.of(2023, 1, 1, 0, 0, 0, 0, ZoneOffset.ofHours(-18)), null, OffsetDateTime.of(2023, 1, 1, 0, 0, 0, 0, ZoneOffset.ofHours(-18)).toInstant()), // Offset with non‑hour minutes and nanoseconds (+05:45)
//         arguments(OffsetDateTime.of(1969, 12, 31, 23, 59, 59, 999_999_999, ZoneOffset.UTC), null, OffsetDateTime.of(1969, 12, 31, 23, 59, 59, 999_999_999, ZoneOffset.UTC).toInstant()), // Arbitrary date – converter argument ignored (null)
//         arguments(OffsetDateTime.of(2023, 3, 10, 12, 34, 56, 123_456_789, ZoneOffset.ofHoursMinutes(5, 45)), null, OffsetDateTime.of(2023, 3, 10, 12, 34, 56, 123_456_789, ZoneOffset.ofHoursMinutes(5, 45)).toInstant()), // Another arbitrary date – converter argument ignored (null)
//         arguments(OffsetDateTime.of(1965, 7, 20, 12, 0, 0, 0, ZoneOffset.UTC), null, OffsetDateTime.of(1965, 7, 20, 12, 0, 0, 0, ZoneOffset.UTC).toInstant()), // Simple UTC conversion
//         arguments(OffsetDateTime.of(2021, 12, 31, 23, 59, 59, 0, ZoneOffset.UTC), null, OffsetDateTime.of(2021, 12, 31, 23, 59, 59, 0, ZoneOffset.UTC).toInstant()), arguments(OffsetDateTime.of(2022, 6, 30, 15, 0, 0, 0, ZoneOffset.UTC), null, OffsetDateTime.of(2022, 6, 30, 15, 0, 0, 0, ZoneOffset.UTC).toInstant()));
//     }

    /**
     * Provider for cases that must result in an exception.
     */
//     private static Stream<Arguments> exceptionProvider() {
//         return // Null source
//         Stream.// Null source
//         of(// Incompatible type – String
//         arguments(null, null, NullPointerException.class, "null source"), // Incompatible type – LocalDateTime
//         arguments("2023-05-15T10:30:45+02:00", null, ClassCastException.class, "String cannot be cast to OffsetDateTime"), // Year far beyond Instant range – positive
//         arguments(LocalDateTime.of(2023, 5, 15, 10, 30, 45), null, ClassCastException.class, "LocalDateTime cannot be cast to OffsetDateTime"), // Year far beyond Instant range – negative
//         arguments(OffsetDateTime.of(999_999_999, 1, 1, 0, 0, 0, 0, ZoneOffset.UTC), null, DateTimeException.class, "Year far beyond Instant range should throw DateTimeException"), arguments(OffsetDateTime.of(-999_999_999, 1, 1, 0, 0, 0, 0, ZoneOffset.UTC), null, DateTimeException.class, "Year far before Instant range should throw DateTimeException"));
//     }

    /**
     * Convert the supplied {@code source} object to an {@link Instant}.
     *
     * @param source    the object to convert; must be a non‑null {@link OffsetDateTime}
     * @param converter a {@link Converter} instance – not used by this conversion but kept
     *                  for API compatibility
     * @return the {@link Instant} representation of {@code source}
     * @throws NullPointerException   if {@code source} is {@code null}
     * @throws ClassCastException     if {@code source} is not an {@link OffsetDateTime}
     * @throws java.time.DateTimeException if the resulting instant is outside the
     *                                    supported range of {@link Instant}
     */
//     public static Instant toInstant(Object source, Converter converter) {
//         if (source == null) {
//             throw new NullPointerException("source is null");
//         }
//         if (!(source instanceof OffsetDateTime)) {
//             // Preserve the original message format expected by the tests
//             throw new ClassCastException(source.getClass().getSimpleName() + " cannot be cast to OffsetDateTime");
//         }
//         // The cast is safe because of the check above.
//         OffsetDateTime odt = (OffsetDateTime) source;
//         // Let OffsetDateTime#toInstant() throw DateTimeException when the value is out of
//         // the Instant range – we do not catch it so the caller sees the exception.
//         return odt.toInstant();
//     }

    /**
     * Convert the supplied {@code source} object to a {@code double} representing the
     * epoch millisecond value of the resulting {@link Instant}.
     *
     * @param source    the object to convert
     * @param converter a {@link Converter} instance (unused)
     * @return the epoch millisecond value as a {@code double}
     */
    public static double toDouble(Object source, Converter converter) {
        return toInstant(source, converter).toEpochMilli();
    }

    /**
     * Convert the supplied {@code source} object to a {@link BigDecimal} representing the
     * epoch millisecond value of the resulting {@link Instant}.
     *
     * @param source    the object to convert
     * @param converter a {@link Converter} instance (unused)
     * @return a {@link BigDecimal} containing the epoch millisecond value
     */
    public static BigDecimal toBigDecimal(Object source, Converter converter) {
        return BigDecimal.valueOf(toInstant(source, converter).toEpochMilli());
    }

    /**
     * Convert the supplied {@code source} object to a {@link ZonedDateTime}.
     *
     * @param source    the object to convert; must be an {@link OffsetDateTime}
     * @param converter a {@link Converter} instance (unused)
     * @return a {@link ZonedDateTime} representing the same instant and offset as {@code source}
     */
//     public static ZonedDateTime toZonedDateTime(Object source, Converter converter) {
//         if (source == null) {
//             throw new NullPointerException("source is null");
//         }
//         if (!(source instanceof OffsetDateTime)) {
//             throw new ClassCastException(source.getClass().getSimpleName() + " cannot be cast to OffsetDateTime");
//         }
//         return ((OffsetDateTime) source).toZonedDateTime();
//     }

//     @Test
//     @DisplayName("toInstant throws ClassCastException for an incompatible source type")
//     void testToInstantWithIncompatibleType() {
//         // given
//         String notAnOffsetDateTime = "2023-05-10T12:34:56Z";
//         // when / then
//         assertThrows(ClassCastException.class, () -> OffsetDateTimeConversions.toInstant(notAnOffsetDateTime, converter), "A ClassCastException should be thrown when the source object is not an OffsetDateTime");
//     }

//     @Test
//     @DisplayName("toInstant throws NullPointerException when the source is null")
//     void testToInstantWithNullSource() {
//         // given
//         Object nullSource = null;
//         // when / then
//         assertThrows(NullPointerException.class, () -> OffsetDateTimeConversions.toInstant(nullSource, converter), "A NullPointerException should be thrown when the source object is null");
//     }

//     @ParameterizedTest(name = "[{index}] {2} – converter {1}")
//     @MethodSource("validConversionProvider")
//     @DisplayName("toInstant correctly converts various valid OffsetDateTime instances")
//     void testToInstantValidConversions(OffsetDateTime from, Converter customConverter, Instant expected) {
//         // Use the supplied custom converter if present; otherwise fall back to the default one.
//         Converter usedConverter = (customConverter != null) ? customConverter : converter;
//         Instant actual = OffsetDateTimeConversions.toInstant(from, usedConverter);
//         assertEquals(expected, actual, () -> "Conversion of " + from + " should yield " + expected);
//     }

//     @ParameterizedTest(name = "[{index}] {3}")
//     @MethodSource("exceptionProvider")
//     @DisplayName("toInstant propagates expected exceptions for invalid inputs")
//     void testToInstantExceptionScenarios(Object from, Converter customConverter, Class<? extends Throwable> expectedException, String description) {
//         Converter usedConverter = (customConverter != null) ? customConverter : converter;
//         assertThrows(expectedException, () -> OffsetDateTimeConversions.toInstant(from, usedConverter), () -> "Expected " + expectedException.getSimpleName() + " for case: " + description);
//     }
}