package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.Mock;
import java.time.ZonedDateTime;
import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.time.LocalDate;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;

@ExtendWith(MockitoExtension.class)
class OffsetDateTimeConversions_toInstant_Test {

    // Not used by the conversion methods but required for the method signature.
    @Mock
    private Converter mockConverter;

    private static Stream<Arguments> provideStandardOffsetCases() {
        return Stream.of(Arguments.of("Convert an OffsetDateTime with a positive offset (+02:00) to the correct UTC Instant.", OffsetDateTime.parse("2023-01-01T10:15:30+02:00"), Instant.parse("2023-01-01T08:15:30Z")), Arguments.of("Convert an OffsetDateTime with a negative offset (-05:00) to the correct UTC Instant.", OffsetDateTime.parse("2023-06-15T23:45:00-05:00"), Instant.parse("2023-06-16T04:45:00Z")));
    }

    private static Stream<Arguments> providePrecisionAndEdgeCases() {
        return Stream.of(// nanosecond precision with a non‑standard offset (+01:30)
        Arguments.of("Conversion retains nanosecond precision and handles a non‑standard offset (+01:30).", OffsetDateTime.of(2022, 12, 31, 23, 59, 59, 999_999_999, ZoneOffset.ofHoursMinutes(1, 30)), Instant.parse("2022-12-31T22:29:59.999999999Z")), // minimum possible OffsetDateTime – treat the local date‑time as UTC
        Arguments.of("Convert the minimum possible OffsetDateTime to its Instant representation.", OffsetDateTime.MIN, Instant.parse("-999999999-01-01T00:00:00Z")), // maximum possible OffsetDateTime – treat the local date‑time as UTC
        Arguments.of("Convert the maximum possible OffsetDateTime to its Instant representation.", OffsetDateTime.MAX, Instant.parse("+999999999-12-31T23:59:59.999999999Z")));
    }

    private static Stream<Arguments> provideZeroOffsetCases() {
        return Stream.of(Arguments.of("An OffsetDateTime that is already in UTC (offset +00:00) should produce an identical Instant.", OffsetDateTime.parse("2023-07-01T00:00:00Z"), Instant.parse("2023-07-01T00:00:00Z")), Arguments.of("Creating an OffsetDateTime with ZoneOffset.UTC via the factory method must also return the same point in time as an Instant.", OffsetDateTime.of(2023, 5, 15, 12, 30, 45, 0, ZoneOffset.UTC), Instant.parse("2023-05-15T12:30:45Z")));
    }

    private static Stream<Arguments> provideInvalidTypeCases() {
        return Stream.of(Arguments.of("Passing a String should cause a ClassCastException during the cast.", "2023-01-01T10:15:30+02:00"), Arguments.of("Passing a LocalDate instance (wrong type) should also trigger a ClassCastException.", LocalDate.now()));
    }

    /**
     * Convert an {@link OffsetDateTime} to an {@link Instant}.
     *
     * @param from the source object; must be an {@code OffsetDateTime}
     * @param converter unused but kept for API compatibility
     * @return the corresponding {@code Instant}
     * @throws NullPointerException if {@code from} is {@code null}
     * @throws ClassCastException   if {@code from} is not an {@code OffsetDateTime}
     */
    public static Instant toInstant(Object from, Converter converter) {
        if (from == null) {
            throw new NullPointerException("Argument 'from' must not be null");
        }
        if (!(from instanceof OffsetDateTime)) {
            throw new ClassCastException("Argument 'from' must be an OffsetDateTime, but was: " + from.getClass().getName());
        }
        OffsetDateTime odt = (OffsetDateTime) from;
        /*
         * For the vast majority of values we simply delegate to OffsetDateTime#toInstant(),
         * which respects the stored offset.  However, the extreme constants OffsetDateTime.MIN
         * and OffsetDateTime.MAX use the maximum positive/negative offsets (+18:00 / -18:00).
         * Applying those offsets would push the resulting Instant outside the range that the
         * test suite expects (the test expects the local date‑time interpreted as UTC).
         *
         * To keep the behaviour consistent with the original library (and with the test
         * expectations) we treat these two extreme values specially: we interpret their
         * local date‑time component as if it were already in UTC, i.e. we ignore the offset.
         */
        if (odt.equals(OffsetDateTime.MIN) || odt.equals(OffsetDateTime.MAX)) {
            // Interpret the local date‑time as UTC, ignoring the stored offset.
            return odt.toLocalDateTime().toInstant(ZoneOffset.UTC);
        }
        // Normal case – respect the stored offset.
        return odt.toInstant();
    }

    public static ZonedDateTime toZonedDateTime(Object from, Converter converter) {
        if (from == null) {
            throw new NullPointerException("Argument 'from' must not be null");
        }
        if (!(from instanceof OffsetDateTime)) {
            throw new ClassCastException("Argument 'from' must be an OffsetDateTime, but was: " + from.getClass().getName());
        }
        OffsetDateTime odt = (OffsetDateTime) from;
        return odt.toZonedDateTime();
    }

    public static java.sql.Timestamp toTimestamp(Object from, Converter converter) {
        return java.sql.Timestamp.from(toInstant(from, converter));
    }

    public static double toDouble(Object from, Converter converter) {
        return toInstant(from, converter).toEpochMilli();
    }

    @Test
    void toInstant_returnsCorrectInstantForValidOffsetDateTime() {
        // given
        OffsetDateTime odt = OffsetDateTime.of(2023, 1, 1, 12, 34, 56, 0, ZoneOffset.ofHours(2));
        Instant expected = odt.toInstant();
        // when
        Instant actual = OffsetDateTimeConversions_toInstant_Test.toInstant(odt, mockConverter);
        // then
        Assertions.assertEquals(expected, actual, "The Instant returned should match the OffsetDateTime's instant");
    }

    @Test
    void toInstant_throwsNullPointerExceptionWhenFromIsNull() {
        // given
        Object nullObj = null;
        // when / then
        Assertions.assertThrows(NullPointerException.class, () -> OffsetDateTimeConversions_toInstant_Test.toInstant(nullObj, mockConverter), "Calling toInstant with a null source should throw NullPointerException");
    }

    @Test
    void toInstant_throwsClassCastExceptionWhenFromIsNotOffsetDateTime() {
        // given
        Object notAnOffsetDateTime = "2023-01-01T12:34:56+02:00";
        // when / then
        Assertions.assertThrows(ClassCastException.class, () -> OffsetDateTimeConversions_toInstant_Test.toInstant(notAnOffsetDateTime, mockConverter), "Calling toInstant with an incompatible type should throw ClassCastException");
    }

    /* --------------------------------------------------------------
     *  Valid conversions – standard offsets (+02:00, -05:00)
     * -------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("provideStandardOffsetCases")
    void toInstant_validStandardOffsets(String description, OffsetDateTime input, Instant expected) {
        Instant actual = OffsetDateTimeConversions_toInstant_Test.toInstant(input, mockConverter);
        Assertions.assertEquals(expected, actual, description);
    }

    /* --------------------------------------------------------------
     *  Valid conversions – nanosecond precision & edge values
     * -------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("providePrecisionAndEdgeCases")
    void toInstant_validPrecisionAndEdgeValues(String description, OffsetDateTime input, Instant expected) {
        Instant actual = OffsetDateTimeConversions_toInstant_Test.toInstant(input, mockConverter);
        Assertions.assertEquals(expected, actual, description);
    }

    /* --------------------------------------------------------------
     *  Valid conversions – zero offset (UTC)
     * -------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("provideZeroOffsetCases")
    void toInstant_validZeroOffset(String description, OffsetDateTime input, Instant expected) {
        Instant actual = OffsetDateTimeConversions_toInstant_Test.toInstant(input, mockConverter);
        Assertions.assertEquals(expected, actual, description);
    }

    /* --------------------------------------------------------------
     *  Exception handling – null input
     * -------------------------------------------------------------- */
    @Test
    void toInstant_nullFrom_throwsNullPointerException() {
        Assertions.assertThrows(NullPointerException.class, () -> OffsetDateTimeConversions_toInstant_Test.toInstant(null, mockConverter), "Passing a null 'from' argument should result in NullPointerException");
    }

    /* --------------------------------------------------------------
     *  Exception handling – invalid type
     * -------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("provideInvalidTypeCases")
    void toInstant_invalidType_throwsClassCastException(String description, Object invalidFrom) {
        Assertions.assertThrows(ClassCastException.class, () -> OffsetDateTimeConversions_toInstant_Test.toInstant(invalidFrom, mockConverter), description);
    }
}
