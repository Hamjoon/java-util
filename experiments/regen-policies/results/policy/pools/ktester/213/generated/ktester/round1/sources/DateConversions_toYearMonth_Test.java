package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import static org.mockito.Mockito.*;
import java.util.Date;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.time.*;
import java.sql.Timestamp;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;

class DateConversions_toYearMonth_Test {

    /* ------------------------------------------------------------------------- */
    interface Converter {

        ConverterOptions getOptions();
    }

    interface ConverterOptions {

        ZoneId getZoneId();
    }

    /**
     * Minimal {@link ConverterOptions} implementation exposing a {@link ZoneId}.
     */
    static class TestConverterOptions implements ConverterOptions {

        private final ZoneId zoneId;

        TestConverterOptions(ZoneId zoneId) {
            this.zoneId = zoneId;
        }

        @Override
        public ZoneId getZoneId() {
            return zoneId;
        }
    }

    /**
     * Simple {@link Converter} implementation that returns the supplied options.
     */
    static class TestConverter implements Converter {

        private final ConverterOptions options;

        TestConverter(ZoneId zoneId) {
            this.options = new TestConverterOptions(zoneId);
        }

        @Override
        public ConverterOptions getOptions() {
            return options;
        }
    }

    /**
     * {@link Converter} whose {@code getOptions()} returns {@code null}.
     */
    static class TestConverterWithNullOptions implements Converter {

        @Override
        public ConverterOptions getOptions() {
            return null;
        }
    }

    /**
     * {@link Converter} whose options return a {@code null} {@link ZoneId}.
     */
    static class TestConverterWithNullZoneId implements Converter {

        private final ConverterOptions options = new ConverterOptions() {

            @Override
            public ZoneId getZoneId() {
                return null;
            }
        };

        @Override
        public ConverterOptions getOptions() {
            return options;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Initialise Mockito annotations (if any @Mock fields are added later).
        MockitoAnnotations.openMocks(this);
    }

    /**
     * Provides a stream of arguments for successful conversions.
     * Each element contains:
     *   – the {@link Date} (or {@link Timestamp}) to convert,
     *   – a {@link Converter} with the desired zone,
     *   – the expected {@link YearMonth}.
     */
    private static Stream<Arguments> validConversionProvider() {
        return Stream.of(// Standard conversion: UTC date 2023‑05‑15 → 2023‑05
        Arguments.of(Date.from(Instant.parse("2023-05-15T10:30:00Z")), new TestConverter(ZoneId.of("UTC")), YearMonth.of(2023, 5), "Standard conversion: a UTC date 2023‑05‑15 with a UTC zone should produce YearMonth 2023‑05."), // Same calendar day in America/New_York (UTC‑4)
        Arguments.of(Date.from(Instant.parse("2023-05-31T23:00:00Z")), new TestConverter(ZoneId.of("America/New_York")), YearMonth.of(2023, 5), "Date close to midnight UTC but still same calendar day in America/New_York (UTC‑4). Resulting YearMonth remains May 2023."), // Crossing month boundary backwards in Los Angeles (UTC‑7)
        Arguments.of(Date.from(Instant.parse("2023-06-01T01:00:00Z")), new TestConverter(ZoneId.of("America/Los_Angeles")), YearMonth.of(2023, 5), "UTC instant 2023‑06‑01 01:00 maps to 2023‑05‑31 18:00 in Los Angeles (UTC‑7), crossing month boundary backward; YearMonth should be May 2023."), // Timestamp near year end, Tokyo (+9) pushes into next year
        Arguments.of(new Timestamp(Instant.parse("2022-12-31T23:30:00Z").toEpochMilli()), new TestConverter(ZoneId.of("Asia/Tokyo")), YearMonth.of(2023, 1), "java.sql.Timestamp is a subclass of Date. Converting 2022‑12‑31 23:30 UTC to Tokyo (UTC+9) yields 2023‑01‑01, so YearMonth becomes January 2023."));
    }

//     @Test
//     void testToYearMonth_WithValidDate_ReturnsCorrectYearMonth() {
//         // GIVEN
//         Date date = Date.from(Instant.parse("2023-03-15T10:30:45Z"));
//         Converter converter = mock(Converter.class);
//         ConverterOptions options = mock(ConverterOptions.class);
//         when(converter.getOptions()).thenReturn(options);
//         when(options.getZoneId()).thenReturn(ZoneId.of("UTC"));
//         // WHEN
//         YearMonth result = DateConversions.toYearMonth(date, converter);
//         // THEN
//         assertEquals(YearMonth.of(2023, 3), result, "The YearMonth derived from the supplied Date should be 2023‑03 when using UTC zone.");
//     }

//     @Test
//     void testToYearMonth_WithNullDate_throwsNullPointerException() {
//         // GIVEN
//         Converter converter = mock(Converter.class);
//         ConverterOptions options = mock(ConverterOptions.class);
//         when(converter.getOptions()).thenReturn(options);
//         when(options.getZoneId()).thenReturn(ZoneId.of("UTC"));
//         // WHEN / THEN
//         assertThrows(NullPointerException.class, () -> DateConversions.toYearMonth(null, converter), "Passing a null Date should result in a NullPointerException.");
//     }

//     @ParameterizedTest(name = "[{index}] {3}")
//     @MethodSource("validConversionProvider")
//     void testToYearMonth_ValidConversions(Date from, Converter converter, YearMonth expected, String description) {
//         // WHEN
//         YearMonth result = DateConversions.toYearMonth(from, converter);
//         // THEN
//         assertEquals(expected, result, description);
//     }

//     @Test
//     void testToYearMonth_WithInvalidFromType_throwsClassCastException() {
//         // GIVEN
//         Object notADate = "2023-05-15";
//         Converter converter = new TestConverter(ZoneId.of("UTC"));
//         // WHEN / THEN
//         assertThrows(ClassCastException.class, () -> DateConversions.toYearMonth(notADate, converter), "A non‑Date source should trigger a ClassCastException.");
//     }

    @Test
    void testToYearMonth_WithNullConverter_throwsNullPointerException() {
        // GIVEN
        Date date = new Date();
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> DateConversions.toYearMonth(date, null), "Passing a null Converter should result in a NullPointerException.");
    }

//     @Test
//     void testToYearMonth_WithNullConverterOptions_throwsNullPointerException() {
//         // GIVEN
//         Date date = new Date();
//         Converter converter = new TestConverterWithNullOptions();
//         // WHEN / THEN
//         assertThrows(NullPointerException.class, () -> DateConversions.toYearMonth(date, converter), "converter.getOptions() returns null; accessing getZoneId() should throw NPE.");
//     }

//     @Test
//     void testToYearMonth_WithNullZoneId_throwsNullPointerException() {
//         // GIVEN
//         Date date = new Date();
//         Converter converter = new TestConverterWithNullZoneId();
//         // WHEN / THEN
//         assertThrows(NullPointerException.class, () -> DateConversions.toYearMonth(date, converter), "converter.getOptions().getZoneId() returns null; atZone(null) should throw NPE.");
//     }
}