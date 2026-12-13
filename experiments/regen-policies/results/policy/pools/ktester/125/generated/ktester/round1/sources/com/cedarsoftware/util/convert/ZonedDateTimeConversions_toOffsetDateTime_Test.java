package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.junit.jupiter.MockitoExtension;
import java.time.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class ZonedDateTimeConversions_toOffsetDateTime_Test {

    /**
     * Converter instance required by the method signature (the method does not use it).
     */
    private Converter converter;

    @BeforeEach
    void setupBeforeEach() {
        // The Converter can be created with a default {@link ConverterOptions} instance – it is not used by the
        // method under test, but we need a non‑null instance to satisfy the signature.
//         converter = new Converter(new ConverterOptions());
    }

    /**
     * Provides all successful conversion cases.
     *
     * Each {@link Arguments} consists of:
     * <ul>
     *   <li>{@code ZonedDateTime} source object</li>
     *   <li>{@code Converter} instance (may be {@code null})</li>
     *   <li>Expected {@code OffsetDateTime}</li>
     * </ul>
     */
//     private static Stream<Arguments> validConversionProvider() {
//         Converter nonNullConverter = new Converter(new ConverterOptions());
//         return Stream.of(// ---- Valid ZonedDateTime conversions ----
//         Arguments.of(ZonedDateTime.parse("2023-03-25T10:15:30+02:00[Europe/Paris]"), null, OffsetDateTime.parse("2023-03-25T10:15:30+02:00")), Arguments.of(ZonedDateTime.parse("2021-12-31T23:00:00-05:00[America/New_York]"), nonNullConverter, OffsetDateTime.parse("2021-12-31T23:00:00-05:00")), Arguments.of(ZonedDateTime.parse("1970-01-01T00:00:00Z[UTC]"), null, OffsetDateTime.parse("1970-01-01T00:00:00Z")), // ---- Extreme offsets ----
//         Arguments.of(ZonedDateTime.parse("2023-01-01T12:00:00+14:00[Pacific/Kiritimati]"), null, OffsetDateTime.parse("2023-01-01T12:00:00+14:00")), Arguments.of(ZonedDateTime.parse("2023-01-01T00:00:00-12:00[Etc/GMT+12]"), null, OffsetDateTime.parse("2023-01-01T00:00:00-12:00")), // ---- Maximum and minimum date‑time values ----
//         Arguments.of(ZonedDateTime.parse("999999999-12-31T23:59:59.999999999+14:00[Pacific/Kiritimati]"), null, OffsetDateTime.parse("999999999-12-31T23:59:59.999999999+14:00")), Arguments.of(ZonedDateTime.parse("-999999999-01-01T00:00:00-12:00[Etc/GMT+12]"), null, OffsetDateTime.parse("-999999999-01-01T00:00:00-12:00")), // ---- Different zones with identical offsets ----
//         Arguments.of(ZonedDateTime.parse("2023-06-15T09:30:00+01:00[Europe/Berlin]"), null, OffsetDateTime.parse("2023-06-15T09:30:00+01:00")), Arguments.of(ZonedDateTime.parse("2023-06-15T09:30:00+01:00[Europe/Paris]"), null, OffsetDateTime.parse("2023-06-15T09:30:00+01:00")), // ---- Daylight‑Saving‑Time transition edge cases ----
//         // Spring‑forward (non‑existent local time is normalised by ZonedDateTime)
//         Arguments.of(ZonedDateTime.parse("2021-03-14T02:30-05:00[America/New_York]"), null, OffsetDateTime.parse("2021-03-14T03:30-04:00")), // Fall‑back (earlier occurrence with -04:00 offset)
//         Arguments.of(ZonedDateTime.parse("2021-11-07T01:30-04:00[America/New_York]"), null, OffsetDateTime.parse("2021-11-07T01:30-04:00")));
//     }

    /**
     * Provides all cases that are expected to throw an exception.
     *
     * Each {@link Arguments} consists of:
     * <ul>
     *   <li>Source object (may be {@code null})</li>
     *   <li>{@code Converter} instance (may be {@code null})</li>
     *   <li>Expected exception class</li>
     * </ul>
     */
    private static Stream<Arguments> exceptionProvider() {
        return Stream.of(// Null source
        Arguments.of(null, null, NullPointerException.class), // Invalid source type
        Arguments.of(LocalDateTime.parse("2023-03-25T10:15:30"), null, ClassCastException.class));
    }

    @Test
    void toOffsetDateTime_WithUtcZonedDateTime_ReturnsEquivalentOffsetDateTime() {
        // GIVEN
        ZonedDateTime zdt = ZonedDateTime.of(2023, 5, 10, 15, 30, 45, 0, ZoneId.of("UTC"));
        OffsetDateTime expected = zdt.toOffsetDateTime();
        // WHEN
        OffsetDateTime actual = ZonedDateTimeConversions.toOffsetDateTime(zdt, converter);
        // THEN
        assertEquals(expected, actual, "The OffsetDateTime should match the UTC ZonedDateTime conversion");
    }

    @Test
    void toOffsetDateTime_WithNonUtcZone_ReturnsOffsetDateTimeWithCorrectOffset() {
        // GIVEN
        // Eastern time (may be -04:00 or -05:00 depending on DST)
        ZoneId zone = ZoneId.of("America/New_York");
        ZonedDateTime zdt = ZonedDateTime.of(2023, 11, 15, 12, 0, 0, 0, zone);
        OffsetDateTime expected = zdt.toOffsetDateTime();
        // WHEN
        OffsetDateTime actual = ZonedDateTimeConversions.toOffsetDateTime(zdt, converter);
        // THEN
        assertEquals(expected, actual, "OffsetDateTime should preserve the original zone offset");
        assertEquals(zdt.getOffset(), actual.getOffset(), "The offset of the resulting OffsetDateTime must equal the ZonedDateTime's offset");
    }

    @Test
    void toOffsetDateTime_WithInvalidSourceType_throwsClassCastException() {
        // GIVEN
        LocalDateTime notAZonedDateTime = LocalDateTime.of(2023, 1, 1, 0, 0);
        // WHEN / THEN
        assertThrows(ClassCastException.class, () -> ZonedDateTimeConversions.toOffsetDateTime(notAZonedDateTime, converter), "A non‑ZonedDateTime source should cause a ClassCastException");
    }

    @Test
    void toOffsetDateTime_WithNullSource_throwsNullPointerException() {
        // GIVEN
        Object nullSource = null;
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> ZonedDateTimeConversions.toOffsetDateTime(nullSource, converter), "Passing null should result in a NullPointerException when the method tries to invoke toOffsetDateTime()");
    }

    @ParameterizedTest(name = "[{index}] {0} → {2}")
    @MethodSource("validConversionProvider")
    void toOffsetDateTime_ValidConversions(ZonedDateTime from, Converter conv, OffsetDateTime expected) {
        // WHEN
        OffsetDateTime actual = ZonedDateTimeConversions.toOffsetDateTime(from, conv);
        // THEN
        assertEquals(expected, actual, () -> "Conversion of " + from + " should produce the expected OffsetDateTime");
    }

    @ParameterizedTest(name = "[{index}] source={0} → throws {2}")
    @MethodSource("exceptionProvider")
    void toOffsetDateTime_InvalidInputs(Object from, Converter conv, Class<? extends Throwable> expectedException) {
        assertThrows(expectedException, () -> ZonedDateTimeConversions.toOffsetDateTime(from, conv), () -> "Calling with source=" + from + " should throw " + expectedException.getSimpleName());
    }
}