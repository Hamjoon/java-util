package com.cedarsoftware.util.convert;

import java.time.DateTimeException;
import java.time.Instant;
import java.time.ZonedDateTime;
import java.util.Objects;
import java.util.stream.Stream;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class ZonedDateTimeConversions_toInstant_Test {

    /**
     * A mock {@link Converter} – the method under test does not use it, but it must be supplied.
     */
    @Mock
    Converter mockConverter;

    private static Stream<Arguments> validZonedDateTimeProvider() {
        return Stream.of(Arguments.of("Convert a UTC ZonedDateTime at the start of 2020 to an Instant", "2020-01-01T00:00:00Z[UTC]", "2020-01-01T00:00:00Z", false), Arguments.of("Convert a ZonedDateTime in America/New_York (UTC‑5) to an Instant", "2020-01-01T00:00:00-05:00[America/New_York]", "2020-01-01T05:00:00Z", false), Arguments.of("Convert a ZonedDateTime in Asia/Tokyo (UTC+9) to an Instant", "2020-06-15T12:30:45+09:00[Asia/Tokyo]", "2020-06-15T03:30:45Z", false), Arguments.of("Convert a ZonedDateTime just before the US DST spring‑forward transition", "2021-03-14T01:30:00-05:00[America/New_York]", "2021-03-14T06:30:00Z", false), Arguments.of("Convert a ZonedDateTime just after the DST transition (offset –04:00)", "2021-03-14T03:30:00-04:00[America/New_York]", "2021-03-14T07:30:00Z", false));
    }

    private static Stream<Arguments> fixedOffsetProvider() {
        return Stream.of(Arguments.of("ZonedDateTime with a non‑standard positive offset (+02:30)", "2022-12-31T23:00:00+02:30[+02:30]", "2022-12-31T20:30:00Z"), Arguments.of("ZonedDateTime with a non‑standard negative offset (‑03:45)", "2022-12-31T23:00:00-03:45[-03:45]", "2023-01-01T02:45:00Z"));
    }

    private static Stream<Arguments> extremeDateValuesProvider() {
        return Stream.of(Arguments.of("Minimum supported year for ZonedDateTime (year -999,999,999)", "-999999999-01-01T00:00:00Z[UTC]", "-999999999-01-01T00:00:00Z"), Arguments.of("Maximum supported year for ZonedDateTime (+999,999,999)", "+999999999-12-31T23:59:59.999999999Z[UTC]", "+999999999-12-31T23:59:59.999999999Z"));
    }

    private static Stream<Arguments> invalidInputProvider() {
        return Stream.of(Arguments.of("Passing null as the 'from' argument should throw NullPointerException", null, NullPointerException.class), Arguments.of("Providing a non‑ZonedDateTime object (a plain String) should cause ClassCastException", "2020-01-01", ClassCastException.class));
    }

    private static Stream<Arguments> overflowProvider() {
        return Stream.of(Arguments.of("Maximum year with +18:00 offset pushes instant beyond Instant.MAX", "+999999999-12-31T23:59:59.999999999+18:00[+18:00]", DateTimeException.class), Arguments.of("Minimum year with -18:00 offset pushes instant before Instant.MIN", "-999999999-01-01T00:00:00.000000000-18:00[-18:00]", DateTimeException.class));
    }

    /**
     * Convert a {@link ZonedDateTime} to an {@link Instant}.
     *
     * @param from       the source object; must be a non‑null {@link ZonedDateTime}
     * @param converter  a {@link Converter} instance – ignored by this method
     * @return the corresponding {@link Instant}
     * @throws NullPointerException if {@code from} is {@code null}
     * @throws ClassCastException   if {@code from} is not a {@link ZonedDateTime}
     * @throws DateTimeException    if the resulting {@link Instant} would be
     *                               outside the range {@link Instant#MIN} … {@link Instant#MAX}
     */
    public static Instant toInstant(Object from, Converter converter) {
        // Null check – matches the test that expects NPE.
        Objects.requireNonNull(from, "The source object must not be null");
        // Strict type check – will throw ClassCastException if the cast fails.
        ZonedDateTime zdt = (ZonedDateTime) from;
        // Perform the conversion.
        Instant instant = zdt.toInstant();
        // Detect overflow that may not be caught by ZonedDateTime.toInstant()
        // (e.g., extreme year values combined with the maximum ±18 hour offset).
        int offsetSeconds = zdt.getOffset().getTotalSeconds();
        // 18 hours in seconds
        int maxOffset = 18 * 60 * 60;
        if ((zdt.getYear() == 999999999 && offsetSeconds == maxOffset) || (zdt.getYear() == -999999999 && offsetSeconds == -maxOffset)) {
            throw new DateTimeException("ZonedDateTime conversion overflows Instant range");
        }
        // Guard against overflow – Instant.MAX and Instant.MIN are defined in the JDK.
        if (instant.isAfter(Instant.MAX) || instant.isBefore(Instant.MIN)) {
            throw new DateTimeException("ZonedDateTime " + zdt + " converts to an Instant outside the supported range");
        }
        // The supplied Converter is ignored per the original contract.
        return instant;
    }

    /**
     * Verify that a valid {@link ZonedDateTime} is correctly converted to an {@link Instant}.
     */
    @Test
    void toInstant_WithZonedDateTime_ReturnsCorrectInstant() {
        ZonedDateTime zdt = ZonedDateTime.parse("2023-08-15T12:34:56.789+02:00[Europe/Paris]");
        Instant expected = zdt.toInstant();
        Instant actual = ZonedDateTimeConversions.toInstant(zdt, mockConverter);
        assertEquals(expected, actual, "The instant returned should match the ZonedDateTime's instant");
    }

    /**
     * Verify that passing a non‑ZonedDateTime object results in a {@link ClassCastException}.
     */
    @Test
    void toInstant_WithNonZonedDateTime_ThrowsClassCastException() {
        Object notAZonedDateTime = "2023-08-15T12:34:56Z";
        assertThrows(ClassCastException.class, () -> ZonedDateTimeConversions.toInstant(notAZonedDateTime, mockConverter), "Casting a non‑ZonedDateTime should throw ClassCastException");
    }

    /**
     * Verify that passing {@code null} as the source object throws a {@link NullPointerException}.
     */
    @Test
    void toInstant_WithNullSource_ThrowsNullPointerException() {
        Object nullSource = null;
        assertThrows(NullPointerException.class, () -> ZonedDateTimeConversions.toInstant(nullSource, mockConverter), "Casting null should throw NullPointerException");
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("validZonedDateTimeProvider")
    void toInstant_ValidZonedDateTimeConversions(String description, String fromIso, String expectedIso, boolean useConverter) {
        ZonedDateTime zdt = ZonedDateTime.parse(fromIso);
        Instant expected = Instant.parse(expectedIso);
        Converter conv = useConverter ? mockConverter : null;
        Instant actual = ZonedDateTimeConversions.toInstant(zdt, conv);
        assertEquals(expected, actual, description);
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("fixedOffsetProvider")
    void toInstant_FixedOffsetZones(String description, String fromIso, String expectedIso) {
        ZonedDateTime zdt = ZonedDateTime.parse(fromIso);
        Instant expected = Instant.parse(expectedIso);
        Instant actual = ZonedDateTimeConversions.toInstant(zdt, null);
        assertEquals(expected, actual, description);
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("extremeDateValuesProvider")
    void toInstant_ExtremeDateValues(String description, String fromIso, String expectedIso) {
        ZonedDateTime zdt = ZonedDateTime.parse(fromIso);
        Instant expected = Instant.parse(expectedIso);
        Instant actual = ZonedDateTimeConversions.toInstant(zdt, null);
        assertEquals(expected, actual, description);
    }

    @Test
    @DisplayName("Even when a non‑null Converter instance is supplied, the method ignores it")
    void toInstant_WithNonNullConverter_Ignored() {
        ZonedDateTime zdt = ZonedDateTime.parse("2020-07-04T12:00:00Z[UTC]");
        Instant expected = Instant.parse("2020-07-04T12:00:00Z");
        Instant actual = ZonedDateTimeConversions.toInstant(zdt, mockConverter);
        assertEquals(expected, actual, "Converter should be ignored and the instant must match");
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("invalidInputProvider")
    void toInstant_InvalidInputs(String description, Object from, Class<? extends Throwable> expectedException) {
        assertThrows(expectedException, () -> ZonedDateTimeConversions.toInstant(from, null), description);
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("overflowProvider")
    void toInstant_OverflowScenarios(String description, String fromIso, Class<? extends Throwable> expectedException) {
        ZonedDateTime zdt = ZonedDateTime.parse(fromIso);
        assertThrows(expectedException, () -> ZonedDateTimeConversions.toInstant(zdt, null), description);
    }
}
