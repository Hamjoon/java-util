package com.cedarsoftware.util.convert;

import java.sql.Timestamp;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.time.*;
import java.util.stream.Stream;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class TimestampConversions_toLocalDateTime_Test {

    @Mock
    private Converter mockConverter;

    @Mock
    private ConverterOptions mockOptions;

    @BeforeEach
    void setupBeforeEach() {
        // The stub is marked as lenient because several tests do not use {@code mockConverter}.
        lenient().when(mockConverter.getOptions()).thenReturn(mockOptions);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset mocks to avoid interaction bleed‑over between tests.
        clearInvocations(mockConverter, mockOptions);
    }

    /**
     * Creates a mock {@link Converter} whose {@link ConverterOptions#getZoneId()} returns {@code zone}.
     */
    private static Converter stubConverter(ZoneId zone) {
        Converter conv = mock(Converter.class);
        ConverterOptions opts = mock(ConverterOptions.class);
        when(conv.getOptions()).thenReturn(opts);
        when(opts.getZoneId()).thenReturn(zone);
        return conv;
    }

    /**
     * Creates a mock {@link Converter} that returns {@code null} for {@code getOptions()}.
     */
    private static Converter stubConverterWithNullOptions() {
        Converter conv = mock(Converter.class);
        when(conv.getOptions()).thenReturn(null);
        return conv;
    }

    /**
     * Supplies all valid conversion cases from the JSON specification.
     */
    private static Stream<Arguments> validConversionProvider() {
        return Stream.of(// ---- Valid Timestamp conversion ----
        Arguments.of("UTC conversion – simple instant", Timestamp.from(Instant.parse("2023-03-15T12:30:45Z")), ZoneId.of("UTC"), LocalDateTime.of(2023, 3, 15, 12, 30, 45)), Arguments.of("America/New_York conversion – same instant shifted -4h", Timestamp.from(Instant.parse("2023-03-15T12:30:45Z")), ZoneId.of("America/New_York"), LocalDateTime.of(2023, 3, 15, 8, 30, 45)), Arguments.of("Asia/Tokyo crossing date boundary", Timestamp.from(Instant.parse("2022-12-31T23:00:00Z")), ZoneId.of("Asia/Tokyo"), LocalDateTime.of(2023, 1, 1, 8, 0, 0)), // ---- Nanosecond precision handling ----
        Arguments.of("UTC with nanoseconds preserved", Timestamp.from(Instant.parse("2023-03-15T12:30:45.123456789Z")), ZoneId.of("UTC"), LocalDateTime.of(2023, 3, 15, 12, 30, 45, 123_456_789)), Arguments.of("America/Los_Angeles with nanoseconds preserved", Timestamp.from(Instant.parse("2023-03-15T12:30:45.123456789Z")), ZoneId.of("America/Los_Angeles"), LocalDateTime.of(2023, 3, 15, 5, 30, 45, 123_456_789)), // ---- Daylight‑Saving‑Time transition handling ----
        Arguments.of("Europe/Paris just before DST jump (CET +01:00)", Timestamp.from(Instant.parse("2023-03-26T00:59:59Z")), ZoneId.of("Europe/Paris"), LocalDateTime.of(2023, 3, 26, 1, 59, 59)), Arguments.of("Europe/Paris just after DST jump (CEST +02:00)", Timestamp.from(Instant.parse("2023-03-26T02:30:00Z")), ZoneId.of("Europe/Paris"), LocalDateTime.of(2023, 3, 26, 4, 30, 0)), // ---- Pre‑1970 epoch handling ----
        Arguments.of("Pre‑1970 UTC", Timestamp.from(Instant.parse("1965-07-20T15:30:00Z")), ZoneId.of("UTC"), LocalDateTime.of(1965, 7, 20, 15, 30, 0)), Arguments.of("Pre‑1970 America/New_York (‑04:00, no DST in 1965‑07‑20)", Timestamp.from(Instant.parse("1965-07-20T15:30:00Z")), ZoneId.of("America/New_York"), LocalDateTime.of(1965, 7, 20, 11, 30, 0)), // ---- Epoch zero conversion ----
        Arguments.of("Epoch instant UTC", Timestamp.from(Instant.EPOCH), ZoneId.of("UTC"), LocalDateTime.of(1970, 1, 1, 0, 0, 0)), Arguments.of("Epoch instant Asia/Kolkata (+05:30)", Timestamp.from(Instant.EPOCH), ZoneId.of("Asia/Kolkata"), LocalDateTime.of(1970, 1, 1, 5, 30, 0)), // ---- Fixed‑offset ZoneId handling ----
        Arguments.of("Fixed offset UTC‑05:00", Timestamp.from(Instant.parse("2022-11-01T12:00:00Z")), ZoneId.of("UTC-05:00"), LocalDateTime.of(2022, 11, 1, 7, 0, 0)));
    }

    /**
     * Verify that a {@link Timestamp} is correctly converted to a {@link LocalDateTime}
     * when the {@link Converter} is configured with the UTC zone.
     */
    @Test
    void testToLocalDateTime_UtcZone() {
        // Arrange – a known instant and the expected LocalDateTime in UTC.
        Instant instant = Instant.parse("2023-06-15T12:34:56.123456789Z");
        Timestamp ts = Timestamp.from(instant);
        LocalDateTime expected = LocalDateTime.of(2023, 6, 15, 12, 34, 56, 123_456_789);
        // Mock the zone returned by ConverterOptions.
        when(mockOptions.getZoneId()).thenReturn(ZoneId.of("UTC"));
        // Act
        LocalDateTime result = TimestampConversions.toLocalDateTime(ts, mockConverter);
        // Assert
        assertEquals(expected, result, "The converted LocalDateTime should match the UTC representation of the instant.");
    }

    /**
     * Verify that a {@link Timestamp} is correctly converted to a {@link LocalDateTime}
     * when the {@link Converter} is configured with a non‑UTC zone.
     */
    @Test
    void testToLocalDateTime_CustomZone() {
        // Arrange – same instant as above, but we expect the time shifted to America/New_York (UTC‑4 in summer).
        Instant instant = Instant.parse("2023-06-15T12:34:56.123456789Z");
        Timestamp ts = Timestamp.from(instant);
        // UTC‑4
        LocalDateTime expected = LocalDateTime.of(2023, 6, 15, 8, 34, 56, 123_456_789);
        when(mockOptions.getZoneId()).thenReturn(ZoneId.of("America/New_York"));
        // Act
        LocalDateTime result = TimestampConversions.toLocalDateTime(ts, mockConverter);
        // Assert
        assertEquals(expected, result, "The converted LocalDateTime should reflect the America/New_York offset.");
    }

    /**
     * Verify that passing a non‑Timestamp object results in a {@link ClassCastException},
     * because the implementation casts the input to {@link Timestamp} without checks.
     */
    @Test
    void testToLocalDateTime_NonTimestampThrows() {
        // Arrange – an object that is not a Timestamp.
        Object notATimestamp = "2023-06-15T12:34:56";
        when(mockOptions.getZoneId()).thenReturn(ZoneId.of("UTC"));
        // Act & Assert
        assertThrows(ClassCastException.class, () -> TimestampConversions.toLocalDateTime(notATimestamp, mockConverter), "A non‑Timestamp source should cause a ClassCastException.");
    }

    /**
     * Verify that a {@code null} source leads to a {@link NullPointerException}
     * (the method dereferences the casted value immediately).
     */
    @Test
    void testToLocalDateTime_NullSourceThrows() {
        // Arrange
        when(mockOptions.getZoneId()).thenReturn(ZoneId.of("UTC"));
        // Act & Assert
        assertThrows(NullPointerException.class, () -> TimestampConversions.toLocalDateTime(null, mockConverter), "A null source should cause a NullPointerException.");
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("validConversionProvider")
    void testToLocalDateTime_ValidConversions(String description, Timestamp source, ZoneId zone, LocalDateTime expected) {
        // Arrange
        Converter conv = stubConverter(zone);
        // Act
        LocalDateTime result = TimestampConversions.toLocalDateTime(source, conv);
        // Assert
        assertEquals(expected, result, description);
    }

    @Test
    void testToLocalDateTime_NullConverterThrows() {
        // Arrange
        Timestamp ts = Timestamp.from(Instant.now());
        // Act & Assert
        assertThrows(NullPointerException.class, () -> TimestampConversions.toLocalDateTime(ts, null), "A null converter should cause a NullPointerException when accessed.");
    }

    @Test
    void testToLocalDateTime_NullOptionsThrows() {
        // Arrange
        Timestamp ts = Timestamp.from(Instant.now());
        // getOptions() returns null
        Converter conv = stubConverterWithNullOptions();
        // Act & Assert
        assertThrows(NullPointerException.class, () -> TimestampConversions.toLocalDateTime(ts, conv), "Null options should cause a NullPointerException when getZoneId() is invoked.");
    }

    @Test
    void testToLocalDateTime_NullZoneIdThrows() {
        // Arrange
        Timestamp ts = Timestamp.from(Instant.now());
        // zoneId is null
        Converter conv = stubConverter(null);
        // Act & Assert
        assertThrows(NullPointerException.class, () -> TimestampConversions.toLocalDateTime(ts, conv), "A null ZoneId should cause a NullPointerException when atZone(null) is called.");
    }

    @Test
    void testToLocalDateTime_DoesNotMutateOriginalTimestamp() {
        // Arrange – create a Timestamp and remember its epoch‑millis.
        Instant instant = Instant.parse("2023-08-10T14:45:00Z");
        Timestamp ts = Timestamp.from(instant);
        long originalMillis = ts.getTime();
        Converter conv = stubConverter(ZoneId.of("UTC"));
        // Act – perform the conversion.
        LocalDateTime result = TimestampConversions.toLocalDateTime(ts, conv);
        // Assert – the result is correct and the original Timestamp is unchanged.
        assertEquals(LocalDateTime.of(2023, 8, 10, 14, 45, 0), result, "Converted LocalDateTime should match the instant in UTC.");
        assertEquals(originalMillis, ts.getTime(), "The original Timestamp must retain its original millisecond value.");
    }
}
