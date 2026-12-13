package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.time.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.Date;
import java.util.TimeZone;
import java.util.stream.Stream;
import static org.junit.jupiter.params.provider.Arguments.arguments;
import java.time.format.DateTimeParseException;

@ExtendWith(MockitoExtension.class)
class StringConversions_toLocalDateTime_Test {

    @Mock
    private Converter // Converter is not used directly by toLocalDateTime,
    mockConverter;

    private static Stream<Arguments> zonedDateTimeProvider() {
        return Stream.of(arguments(ZonedDateTime.of(2023, 5, 10, 15, 30, 45, 0, ZoneId.of("UTC")), LocalDateTime.of(2023, 5, 10, 15, 30, 45)), arguments(ZonedDateTime.of(2023, 12, 31, 23, 59, 59, 0, ZoneId.of("America/New_York")), LocalDateTime.of(2023, 12, 31, 23, 59, 59)));
    }

    private static Stream<Arguments> isoStringProvider() {
        return Stream.of(arguments("2023-05-10T15:30:45+02:00[Europe/Paris]", LocalDateTime.of(2023, 5, 10, 15, 30, 45)), arguments("2023-05-10T13:30:45Z", LocalDateTime.of(2023, 5, 10, 13, 30, 45)));
    }

    /**
     * Verify that a {@code null} source value results in {@code null}.
     */
    @Test
    void toLocalDateTime_NullInput_ReturnsNull() {
        LocalDateTime result = StringConversions.toLocalDateTime(null, mockConverter);
        assertNull(result, "Converting a null value should return null.");
    }

    /**
     * When the source object is already a {@link ZonedDateTime},
     * the method should return the equivalent {@link LocalDateTime}
     * (i.e. the date‑time part without the zone information).
     */
    @Test
    void toLocalDateTime_ZonedDateTimeInput_ReturnsLocalDateTime() {
        ZonedDateTime zdt = ZonedDateTime.of(2023, 8, 15, 12, 34, 56, 123_456_789, ZoneId.of("America/New_York"));
        LocalDateTime expected = zdt.toLocalDateTime();
        LocalDateTime actual = StringConversions.toLocalDateTime(zdt, mockConverter);
        assertEquals(expected, actual, "The LocalDateTime extracted from ZonedDateTime is incorrect.");
    }

    /**
     * An unsupported source type (e.g., {@link Integer}) should result in {@code null}
     * because {@code toZonedDateTime} will return {@code null}, and the method
     * propagates that as a {@code null} result.
     */
    @Test
    void toLocalDateTime_UnsupportedType_ReturnsNull() {
        Integer unsupported = 42;
        LocalDateTime result = StringConversions.toLocalDateTime(unsupported, mockConverter);
        assertNull(result, "Converting an unsupported type should return null.");
    }

    /**
     * A {@link String} that represents an ISO‑8601 date‑time should be converted
     * to a {@link LocalDateTime}. This test relies on the actual conversion logic
     * inside {@code StringConversions.toZonedDateTime}, which in turn uses the
     * supplied {@link Converter}. The default {@code Converter} implementation
     * can handle ISO strings, so we instantiate a real one with default options.
     */
//     @Test
//     void toLocalDateTime_IsoStringInput_ReturnsLocalDateTime() {
//         // Use a real Converter with default configuration.
//         Converter realConverter = new Converter(new ConverterOptions());
//         String isoString = "2023-08-15T12:34:56";
//         LocalDateTime result = StringConversions.toLocalDateTime(isoString, realConverter);
//         // The expected LocalDateTime is the same instant interpreted in the system default zone.
//         ZoneId systemZone = ZoneId.systemDefault();
//         ZonedDateTime expectedZdt = LocalDateTime.parse(isoString).atZone(systemZone);
//         LocalDateTime expected = expectedZdt.toLocalDateTime();
//         assertEquals(expected, result, "ISO‑8601 string should be converted to the correct LocalDateTime.");
//     }

    /**
     * Direct {@link ZonedDateTime} inputs – the method should strip the zone
     * and return the underlying {@link LocalDateTime}.
     */
    @ParameterizedTest(name = "[{index}] ZonedDateTime {0} -> LocalDateTime {1}")
    @MethodSource("zonedDateTimeProvider")
    void toLocalDateTime_ZonedDateTimeInputs_ReturnsLocalDateTime(ZonedDateTime input, LocalDateTime expected) {
        LocalDateTime actual = StringConversions.toLocalDateTime(input, mockConverter);
        assertEquals(expected, actual, "LocalDateTime extracted from ZonedDateTime does not match expected value.");
    }

    /**
     * ISO‑8601 {@link String} inputs – both with an explicit zone ID and with a
     * simple offset. The conversion should yield the date‑time part only.
     */
//     @ParameterizedTest(name = "[{index}] String \"{0}\" -> LocalDateTime {1}")
//     @MethodSource("isoStringProvider")
//     void toLocalDateTime_IsoStringInputs_ReturnsLocalDateTime(String isoString, LocalDateTime expected) {
//         Converter realConverter = new Converter(new ConverterOptions());
//         LocalDateTime actual = StringConversions.toLocalDateTime(isoString, realConverter);
//         assertEquals(expected, actual, "ISO‑8601 string conversion produced an unexpected LocalDateTime.");
//     }

    /**
     * Conversion from {@link java.util.Date}. The test forces the JVM default
     * time‑zone to UTC to make the expectation deterministic.
     */
//     @Test
//     void toLocalDateTime_DateInput_ReturnsLocalDateTime() {
//         // Preserve the original default zone and force UTC for the duration of the test.
//         TimeZone original = TimeZone.getDefault();
//         TimeZone.setDefault(TimeZone.getTimeZone("UTC"));
//         try {
//             Instant instant = Instant.parse("2023-05-10T15:30:45Z");
//             Date date = Date.from(instant);
//             Converter realConverter = new Converter(new ConverterOptions());
//             LocalDateTime expected = LocalDateTime.ofInstant(instant, ZoneOffset.UTC);
//             LocalDateTime actual = StringConversions.toLocalDateTime(date, realConverter);
//             assertEquals(expected, actual, "Date conversion did not produce the expected LocalDateTime.");
//         } finally {
//             // Restore the original default zone to avoid side‑effects on other tests.
//             TimeZone.setDefault(original);
//         }
//     }

    /**
     * Conversion from {@link Instant}. As with {@code Date}, the JVM default
     * zone is forced to UTC for deterministic results.
     */
//     @Test
//     void toLocalDateTime_InstantInput_ReturnsLocalDateTime() {
//         TimeZone original = TimeZone.getDefault();
//         TimeZone.setDefault(TimeZone.getTimeZone("UTC"));
//         try {
//             Instant instant = Instant.parse("2023-05-10T15:30:45Z");
//             Converter realConverter = new Converter(new ConverterOptions());
//             LocalDateTime expected = LocalDateTime.ofInstant(instant, ZoneOffset.UTC);
//             LocalDateTime actual = StringConversions.toLocalDateTime(instant, realConverter);
//             assertEquals(expected, actual, "Instant conversion did not produce the expected LocalDateTime.");
//         } finally {
//             TimeZone.setDefault(original);
//         }
//     }

    /**
     * Unsupported source type – the method should return {@code null}.
     */
    @Test
    void toLocalDateTime_UnsupportedObject_ReturnsNull() {
        String unsupported = "I am not a date";
        LocalDateTime result = StringConversions.toLocalDateTime(unsupported, mockConverter);
        assertNull(result, "Unsupported input should result in null.");
    }

    /**
     * A malformed date‑time string should cause a {@link DateTimeParseException}
     * to be thrown (propagated from {@code toZonedDateTime}).
     */
//     @Test
//     void toLocalDateTime_MalformedString_ThrowsDateTimeParseException() {
//         Converter realConverter = new Converter(new ConverterOptions());
//         String badString = "not-a-date-time";
//         assertThrows(DateTimeParseException.class, () -> StringConversions.toLocalDateTime(badString, realConverter), "Malformed string should trigger DateTimeParseException.");
//     }

    /**
     * A syntactically correct ISO‑8601 string that contains an unknown zone ID
     * should result in a {@link DateTimeException} (specifically a {@code ZoneRulesException}).
     */
//     @Test
//     void toLocalDateTime_InvalidZoneIdentifier_ThrowsDateTimeException() {
//         Converter realConverter = new Converter(new ConverterOptions());
//         String invalidZoneString = "2023-05-10T15:30:45+02:00[Invalid/Zone]";
//         assertThrows(DateTimeException.class, () -> StringConversions.toLocalDateTime(invalidZoneString, realConverter), "String with an invalid zone ID should trigger DateTimeException.");
//     }
}