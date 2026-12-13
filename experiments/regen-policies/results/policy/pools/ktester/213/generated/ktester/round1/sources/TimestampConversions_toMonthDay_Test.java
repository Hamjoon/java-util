package com.cedarsoftware.util.convert;

import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.MonthDay;
import java.time.ZoneId;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.util.stream.Stream;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

@ExtendWith(MockitoExtension.class)
class TimestampConversions_toMonthDay_Test {

    /**
     * Mocked {@link Converter} used for the conversion.
     */
    @Mock
    private Converter mockConverter;

    /**
     * Mocked {@link ConverterOptions} returned by the mocked converter.
     */
    @Mock
    private ConverterOptions mockOptions;

    @BeforeEach
    void setupBeforeEach() {
        // Initialise Mockito annotations (handled automatically by @ExtendWith, but kept for clarity)
        MockitoAnnotations.openMocks(this);
        // Configure the mock converter to return the mock options,
        // and the mock options to return the system default zone.
        when(mockConverter.getOptions()).thenReturn(mockOptions);
        when(mockOptions.getZoneId()).thenReturn(ZoneId.systemDefault());
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset mocks to avoid interaction leakage between tests.
        reset(mockConverter, mockOptions);
    }

    /**
     * Helper that creates a {@link Timestamp} from a date string and time components.
     */
    private Timestamp createTimestamp(String dateStr, int hour, int minute, int second, int nanos) {
        return Timestamp.from(java.time.LocalDate.parse(dateStr).atTime(hour, minute, second, nanos).atZone(ZoneId.systemDefault()).toInstant());
    }

    /**
     * Provider for the “Valid conversions” group.
     */
    private static Stream<Arguments> validConversionProvider() {
        return Stream.of(// Standard conversion – UTC
        Arguments.of(Timestamp.valueOf("2023-05-15 10:30:00"), ZoneId.of("UTC"), MonthDay.of(5, 15)), // Zone shift – New York (same calendar day)
        Arguments.of(Timestamp.valueOf("2023-05-15 23:00:00"), ZoneId.of("America/New_York"), MonthDay.of(5, 15)), // Cross‑date conversion – Los Angeles (previous day)
        Arguments.of(Timestamp.valueOf("2023-05-16 01:30:00"), ZoneId.of("America/Los_Angeles"), MonthDay.of(5, 15)));
    }

    /**
     * Provider for the “Edge cases” group.
     */
    private static Stream<Arguments> edgeCaseProvider() {
        return Stream.of(// Leap‑day
        Arguments.of(Timestamp.valueOf("2020-02-29 12:00:00"), ZoneId.of("UTC"), MonthDay.of(2, 29)), // End‑of‑year
        Arguments.of(Timestamp.valueOf("2021-12-31 23:59:59"), ZoneId.of("UTC"), MonthDay.of(12, 31)), // Start‑of‑year
        Arguments.of(Timestamp.valueOf("2021-01-01 00:00:00"), ZoneId.of("UTC"), MonthDay.of(1, 1)), // Zone‑ahead – Tokyo (+9) moves date forward
        Arguments.of(Timestamp.valueOf("2023-05-15 23:30:00"), ZoneId.of("Asia/Tokyo"), MonthDay.of(5, 16)), // Nanosecond‑insensitive – nanoseconds are ignored for the date part
        Arguments.of(Timestamp.valueOf("2023-03-10 00:00:00.123456789"), ZoneId.of("UTC"), MonthDay.of(3, 10)));
    }

    /**
     * Provider for the “Error handling”, “Null converter”, “Null converter options”, etc.
     */
    private static Stream<Arguments> errorHandlingProvider() {
        // Helper to create a mock converter that returns a given zone (or null)
        java.util.function.Function<ZoneId, Converter> zoneToConverter = zone -> {
            Converter c = mock(Converter.class);
            ConverterOptions o = mock(ConverterOptions.class);
            when(c.getOptions()).thenReturn(o);
            when(o.getZoneId()).thenReturn(zone);
            return c;
        };
        // Converter with null options
        Converter converterWithNullOptions = mock(Converter.class);
        when(converterWithNullOptions.getOptions()).thenReturn(null);
        // Converter whose options return null ZoneId
        Converter converterWithNullZone = mock(Converter.class);
        ConverterOptions optsNullZone = mock(ConverterOptions.class);
        when(converterWithNullZone.getOptions()).thenReturn(optsNullZone);
        when(optsNullZone.getZoneId()).thenReturn(null);
        return Stream.of(// Null source object
        Arguments.of(null, zoneToConverter.apply(ZoneId.of("UTC")), NullPointerException.class), // Invalid source type – java.util.Date
        Arguments.of(new java.util.Date(), zoneToConverter.apply(ZoneId.of("UTC")), ClassCastException.class), // Converter with null ZoneId
        Arguments.of(Timestamp.valueOf("2023-05-15 10:00:00"), converterWithNullZone, NullPointerException.class), // Null converter
        Arguments.of(Timestamp.valueOf("2023-05-15 10:00:00"), null, NullPointerException.class), // Null converter options
        Arguments.of(Timestamp.valueOf("2023-05-15 10:00:00"), converterWithNullOptions, NullPointerException.class), // Invalid source type – String
        Arguments.of("2023-05-15 10:00:00", zoneToConverter.apply(ZoneId.of("UTC")), ClassCastException.class));
    }

    @Test
    void testToMonthDay() {
        // Arrange – a set of timestamps covering typical edge cases.
        Timestamp ts1 = createTimestamp("1888-01-02", 3, 45, 20, 222_222_222);
        Timestamp ts2 = createTimestamp("1969-12-31", 14, 25, 35, 444_444_444);
        Timestamp ts3 = createTimestamp("1970-01-01", 8, 50, 40, 666_666_666);
        Timestamp ts4 = createTimestamp("2023-06-15", 17, 10, 5, 999_999_999);
        // Act – invoke the focal method.
        MonthDay md1 = TimestampConversions.toMonthDay(ts1, mockConverter);
        MonthDay md2 = TimestampConversions.toMonthDay(ts2, mockConverter);
        MonthDay md3 = TimestampConversions.toMonthDay(ts3, mockConverter);
        MonthDay md4 = TimestampConversions.toMonthDay(ts4, mockConverter);
        // Assert – verify the resulting MonthDay values.
        assertEquals(MonthDay.of(1, 2), md1, "1888‑01‑02 should map to MonthDay 01‑02");
        assertEquals(MonthDay.of(12, 31), md2, "1969‑12‑31 should map to MonthDay 12‑31");
        assertEquals(MonthDay.of(1, 1), md3, "1970‑01‑01 should map to MonthDay 01‑01");
        assertEquals(MonthDay.of(6, 15), md4, "2023‑06‑15 should map to MonthDay 06‑15");
    }

    /**
     * Valid conversions – normal dates and zone shifts.
     */
    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("validConversionProvider")
    void testValidConversions(Timestamp ts, ZoneId zone, MonthDay expected) {
        // Arrange – mock a converter that returns the supplied zone.
        Converter converter = mock(Converter.class);
        ConverterOptions options = mock(ConverterOptions.class);
        when(converter.getOptions()).thenReturn(options);
        when(options.getZoneId()).thenReturn(zone);
        // Act
        MonthDay result = TimestampConversions.toMonthDay(ts, converter);
        // Assert
        assertEquals(expected, result);
    }

    /**
     * Edge‑case dates – leap day, year boundaries, nanosecond‑insensitivity, etc.
     */
    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("edgeCaseProvider")
    void testEdgeCases(Timestamp ts, ZoneId zone, MonthDay expected) {
        Converter converter = mock(Converter.class);
        ConverterOptions options = mock(ConverterOptions.class);
        when(converter.getOptions()).thenReturn(options);
        when(options.getZoneId()).thenReturn(zone);
        MonthDay result = TimestampConversions.toMonthDay(ts, converter);
        assertEquals(expected, result);
    }

    /**
     * Scenarios that must throw an exception.
     */
    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("errorHandlingProvider")
    void testErrorHandling(Object from, Converter converter, Class<? extends Throwable> expectedException) {
        assertThrows(expectedException, () -> TimestampConversions.toMonthDay(from, converter));
    }
}
