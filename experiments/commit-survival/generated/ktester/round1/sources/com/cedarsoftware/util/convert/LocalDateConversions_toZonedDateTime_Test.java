package com.cedarsoftware.util.convert;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import static org.mockito.Mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import java.time.ZoneOffset;

@ExtendWith(MockitoExtension.class)
class LocalDateConversions_toZonedDateTime_Test {

    @Mock
    private Converter // mock of the Converter passed to the method
    mockConverter;

    @Mock
    private ConverterOptions // mock of the ConverterOptions returned by the Converter
    mockOptions;

    private AutoCloseable mocks;

    @BeforeEach
    void setupBeforeEach() {
        // Initialise Mockito annotations for this test instance.
        mocks = MockitoAnnotations.openMocks(this);
        // By default the Converter returns the mocked options.
        when(mockConverter.getOptions()).thenReturn(mockOptions);
    }

    @AfterEach
    void teardownAfterEach() throws Exception {
        // Reset mocks after each test to avoid cross‑test interference.
        reset(mockConverter, mockOptions);
        mocks.close();
    }

    /**
     * Verify that a LocalDate is converted to a ZonedDateTime at midnight
     * using the ZoneId supplied by the ConverterOptions.
     */
    @Test
    void testToZonedDateTime_UsesZoneFromOptions() {
        // Arrange
        ZoneId zone = ZoneId.of("UTC");
        when(mockOptions.getZoneId()).thenReturn(zone);
        LocalDate input = LocalDate.of(2022, 1, 1);
        // Act
        ZonedDateTime result = LocalDateConversions.toZonedDateTime(input, mockConverter);
        // Assert
        assertNotNull(result, "Result should not be null");
        assertEquals(input, result.toLocalDate(), "Date part should match the input LocalDate");
        assertEquals(LocalTime.MIDNIGHT, result.toLocalTime(), "Time part should be midnight");
        assertEquals(zone, result.getZone(), "Zone should be the one provided by ConverterOptions");
    }

    /**
     * Verify conversion works with a non‑UTC zone (e.g., America/New_York).
     */
    @Test
    void testToZonedDateTime_WithDifferentZone() {
        // Arrange
        ZoneId zone = ZoneId.of("America/New_York");
        when(mockOptions.getZoneId()).thenReturn(zone);
        LocalDate input = LocalDate.of(2023, 8, 15);
        // Act
        ZonedDateTime result = LocalDateConversions.toZonedDateTime(input, mockConverter);
        // Assert
        assertEquals(input, result.toLocalDate(), "Date part should match the input LocalDate");
        assertEquals(LocalTime.MIDNIGHT, result.toLocalTime(), "Time part should be midnight");
        assertEquals(zone, result.getZone(), "Zone should be the one provided by ConverterOptions");
    }

    /**
     * Verify that passing a non‑LocalDate object results in a ClassCastException.
     */
    @Test
    void testToZonedDateTime_InvalidInputThrows() {
        // Arrange
        when(mockOptions.getZoneId()).thenReturn(ZoneId.of("UTC"));
        // a String, not a LocalDate
        Object invalidInput = "2022-01-01";
        // Act & Assert
        assertThrows(ClassCastException.class, () -> LocalDateConversions.toZonedDateTime(invalidInput, mockConverter), "A non‑LocalDate input should cause a ClassCastException");
    }

    /**
     * Default UTC zone conversion – the stubbed {@link ConverterOptions}
     * returns {@code ZoneId.of("UTC")}.
     */
    @Test
    void testToZonedDateTime_DefaultUtcZone() {
        // Arrange
        ZoneId utc = ZoneId.of("UTC");
        when(mockOptions.getZoneId()).thenReturn(utc);
        LocalDate input = LocalDate.of(2023, 5, 15);
        ZonedDateTime expected = ZonedDateTime.of(input, LocalTime.MIDNIGHT, utc);
        // Act
        ZonedDateTime result = LocalDateConversions.toZonedDateTime(input, mockConverter);
        // Assert
        assertEquals(expected, result);
    }

    /**
     * Custom time‑zone conversion (America/New_York).
     */
    @Test
    void testToZonedDateTime_CustomZone() {
        // Arrange
        ZoneId zone = ZoneId.of("America/New_York");
        when(mockOptions.getZoneId()).thenReturn(zone);
        LocalDate input = LocalDate.of(2022, 12, 31);
        ZonedDateTime expected = ZonedDateTime.of(input, LocalTime.MIDNIGHT, zone);
        // Act
        ZonedDateTime result = LocalDateConversions.toZonedDateTime(input, mockConverter);
        // Assert
        assertEquals(expected, result);
    }

    /**
     * Conversion with a non‑standard offset (+02:30).
     */
    @Test
    void testToZonedDateTime_NonHourOffset() {
        // Arrange
        ZoneOffset offset = ZoneOffset.ofHoursMinutes(2, 30);
        when(mockOptions.getZoneId()).thenReturn(offset);
        LocalDate input = LocalDate.of(2023, 8, 15);
        ZonedDateTime expected = ZonedDateTime.of(input, LocalTime.MIDNIGHT, offset);
        // Act
        ZonedDateTime result = LocalDateConversions.toZonedDateTime(input, mockConverter);
        // Assert
        assertEquals(expected, result);
    }

    /**
     * Conversion on a DST transition day (America/New_York, 2021‑03‑14).
     * The method should still produce midnight with the correct zone.
     */
    @Test
    void testToZonedDateTime_DSTTransition() {
        // Arrange
        ZoneId zone = ZoneId.of("America/New_York");
        when(mockOptions.getZoneId()).thenReturn(zone);
        LocalDate input = LocalDate.of(2021, 3, 14);
        ZonedDateTime expected = ZonedDateTime.of(input, LocalTime.MIDNIGHT, zone);
        // Act
        ZonedDateTime result = LocalDateConversions.toZonedDateTime(input, mockConverter);
        // Assert
        assertEquals(expected, result);
    }

    /**
     * Leap‑day conversion (2020‑02‑29) with UTC.
     */
    @Test
    void testToZonedDateTime_LeapDay() {
        // Arrange
        ZoneId utc = ZoneId.of("UTC");
        when(mockOptions.getZoneId()).thenReturn(utc);
        LocalDate input = LocalDate.of(2020, 2, 29);
        ZonedDateTime expected = ZonedDateTime.of(input, LocalTime.MIDNIGHT, utc);
        // Act
        ZonedDateTime result = LocalDateConversions.toZonedDateTime(input, mockConverter);
        // Assert
        assertEquals(expected, result);
    }

    /**
     * Minimum supported {@link LocalDate} (year -999999999) with UTC.
     */
    @Test
    void testToZonedDateTime_MinLocalDate() {
        // Arrange
        ZoneId utc = ZoneId.of("UTC");
        when(mockOptions.getZoneId()).thenReturn(utc);
        LocalDate input = LocalDate.MIN;
        ZonedDateTime expected = ZonedDateTime.of(input, LocalTime.MIDNIGHT, utc);
        // Act
        ZonedDateTime result = LocalDateConversions.toZonedDateTime(input, mockConverter);
        // Assert
        assertEquals(expected, result);
    }

    /**
     * Maximum supported {@link LocalDate} (year +999999999) with UTC.
     */
    @Test
    void testToZonedDateTime_MaxLocalDate() {
        // Arrange
        ZoneId utc = ZoneId.of("UTC");
        when(mockOptions.getZoneId()).thenReturn(utc);
        LocalDate input = LocalDate.MAX;
        ZonedDateTime expected = ZonedDateTime.of(input, LocalTime.MIDNIGHT, utc);
        // Act
        ZonedDateTime result = LocalDateConversions.toZonedDateTime(input, mockConverter);
        // Assert
        assertEquals(expected, result);
    }

    /**
     * Passing {@code null} as the {@code from} argument should result in a
     * {@link NullPointerException} because the cast to {@link LocalDate}
     * yields {@code null} and {@code ZonedDateTime.of} rejects it.
     */
    @Test
    void testToZonedDateTime_NullFrom_ThrowsNPE() {
        // Arrange
        when(mockOptions.getZoneId()).thenReturn(ZoneId.of("UTC"));
        Object nullFrom = null;
        // Act & Assert
        assertThrows(NullPointerException.class, () -> LocalDateConversions.toZonedDateTime(nullFrom, mockConverter));
    }

    /**
     * Passing a non‑{@link LocalDate} object (e.g., a {@code String}) should
     * cause a {@link ClassCastException}.
     */
    @Test
    void testToZonedDateTime_InvalidType_ThrowsClassCastException() {
        // Arrange
        when(mockOptions.getZoneId()).thenReturn(ZoneId.of("UTC"));
        Object invalid = "2023-01-01";
        // Act & Assert
        assertThrows(ClassCastException.class, () -> LocalDateConversions.toZonedDateTime(invalid, mockConverter));
    }

    /**
     * Passing {@code null} as the {@code converter} argument should cause a
     * {@link NullPointerException} when {@code getOptions()} is invoked.
     */
    @Test
    void testToZonedDateTime_NullConverter_ThrowsNPE() {
        // Arrange
        LocalDate input = LocalDate.of(2021, 7, 4);
        Converter nullConverter = null;
        // Act & Assert
        assertThrows(NullPointerException.class, () -> LocalDateConversions.toZonedDateTime(input, nullConverter));
    }

    /**
     * When {@code converter.getOptions()} returns {@code null}, a
     * {@link NullPointerException} is expected when the method attempts to
     * call {@code getZoneId()} on the null reference.
     */
    @Test
    void testToZonedDateTime_ConverterWithNullOptions_ThrowsNPE() {
        // Arrange
        when(mockConverter.getOptions()).thenReturn(null);
        LocalDate input = LocalDate.of(2020, 1, 1);
        // Act & Assert
        assertThrows(NullPointerException.class, () -> LocalDateConversions.toZonedDateTime(input, mockConverter));
    }

    /**
     * When {@code options.getZoneId()} returns {@code null}, a
     * {@link NullPointerException} is thrown by {@code ZonedDateTime.of}.
     */
    @Test
    void testToZonedDateTime_OptionsWithNullZoneId_ThrowsNPE() {
        // Arrange
        when(mockOptions.getZoneId()).thenReturn(null);
        LocalDate input = LocalDate.of(2019, 11, 30);
        // Act & Assert
        assertThrows(NullPointerException.class, () -> LocalDateConversions.toZonedDateTime(input, mockConverter));
    }

    /**
     * If {@code converter.getOptions()} itself throws an exception, the method
     * should propagate it unchanged.
     */
    @Test
    void testToZonedDateTime_OptionsGetterThrows() {
        // Arrange
        IllegalStateException cause = new IllegalStateException("options failure");
        when(mockConverter.getOptions()).thenThrow(cause);
        LocalDate input = LocalDate.of(2023, 1, 1);
        // Act & Assert
        IllegalStateException thrown = assertThrows(IllegalStateException.class, () -> LocalDateConversions.toZonedDateTime(input, mockConverter));
        assertSame(cause, thrown);
    }

    /**
     * If {@code options.getZoneId()} throws an exception, it should be
     * propagated to the caller.
     */
    @Test
    void testToZonedDateTime_ZoneIdGetterThrows() {
        // Arrange
        IllegalArgumentException cause = new IllegalArgumentException("zoneId failure");
        when(mockOptions.getZoneId()).thenThrow(cause);
        LocalDate input = LocalDate.of(2023, 1, 1);
        // Act & Assert
        IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class, () -> LocalDateConversions.toZonedDateTime(input, mockConverter));
        assertSame(cause, thrown);
    }
}
