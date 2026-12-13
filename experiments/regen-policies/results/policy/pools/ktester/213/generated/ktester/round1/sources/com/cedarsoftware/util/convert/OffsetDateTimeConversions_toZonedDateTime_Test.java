package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.junit.jupiter.MockitoExtension;
import java.time.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.time.format.DateTimeParseException;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class OffsetDateTimeConversions_toZonedDateTime_Test {

    @Mock
    private Converter mockConverter;

    @Mock
    private ConverterOptions mockOptions;

    private AutoCloseable mocks;

    @BeforeEach
    void setupBeforeEach() {
        // Initialise @Mock fields.
        mocks = MockitoAnnotations.openMocks(this);
        // Default behaviour: the converter returns the mocked options,
        // and the options return a deterministic ZoneId (UTC).
        when(mockConverter.getOptions()).thenReturn(mockOptions);
        when(mockOptions.getZoneId()).thenReturn(ZoneId.of("UTC"));
    }

    @AfterEach
    void teardownAfterEach() throws Exception {
        // Close the Mockito openMocks resource.
        mocks.close();
    }

    /**
     * Provides a stream of successful conversion scenarios.
     *
     * Each argument consists of:
     * <ul>
     *   <li>source {@link OffsetDateTime}</li>
     *   <li>target zone id string (as supplied by the stubbed {@code ConverterOptions})</li>
     *   <li>expected {@link ZonedDateTime}</li>
     * </ul>
     */
    private static Stream<Arguments> successfulConversionProvider() {
        return Stream.of(// Simple conversion with different zone
        Arguments.of(OffsetDateTime.of(2023, 5, 10, 12, 30, 0, 0, ZoneOffset.ofHours(-5)), "America/New_York", ZonedDateTime.ofInstant(Instant.parse("2023-05-10T17:30:00Z"), ZoneId.of("America/New_York"))), // UTC source to Europe/Paris (UTC+1 at that date)
        Arguments.of(OffsetDateTime.of(2022, 12, 31, 23, 0, 0, 0, ZoneOffset.UTC), "Europe/Paris", ZonedDateTime.ofInstant(Instant.parse("2022-12-31T23:00:00Z"), ZoneId.of("Europe/Paris"))), // DST spring‑forward transition in US
        Arguments.of(OffsetDateTime.of(2021, 3, 14, 2, 30, 0, 0, ZoneOffset.ofHours(-5)), "America/New_York", ZonedDateTime.ofInstant(Instant.parse("2021-03-14T07:30:00Z"), ZoneId.of("America/New_York"))), // Same zone as offset (Europe/Paris summer offset +02:00)
        Arguments.of(OffsetDateTime.of(2023, 6, 1, 12, 0, 0, 0, ZoneOffset.ofHours(2)), "Europe/Paris", ZonedDateTime.ofInstant(Instant.parse("2023-06-01T10:00:00Z"), ZoneId.of("Europe/Paris"))), // Offset with minutes (+05:30) to matching Asia/Kolkata zone
        Arguments.of(OffsetDateTime.of(2022, 1, 15, 8, 45, 0, 0, ZoneOffset.ofHoursMinutes(5, 30)), "Asia/Kolkata", ZonedDateTime.ofInstant(Instant.parse("2022-01-15T03:15:00Z"), ZoneId.of("Asia/Kolkata"))), // Extreme future date with nanosecond precision
        Arguments.of(OffsetDateTime.of(9999, 12, 31, 23, 59, 59, 999_999_999, ZoneOffset.UTC), "UTC", ZonedDateTime.ofInstant(Instant.parse("9999-12-31T23:59:59.999999999Z"), ZoneId.of("UTC"))), // Nanosecond precision with different zone (America/Sao_Paulo, UTC‑3)
        Arguments.of(OffsetDateTime.of(2023, 3, 1, 0, 0, 0, 123_456_789, ZoneOffset.ofHours(-3)), "America/Sao_Paulo", ZonedDateTime.ofInstant(Instant.parse("2023-03-01T03:00:00.123456789Z"), ZoneId.of("America/Sao_Paulo"))), // Fixed‑offset ZoneId (+03:00) while source offset is -02:00
        Arguments.of(OffsetDateTime.of(2024, 7, 20, 15, 0, 0, 0, ZoneOffset.ofHours(-2)), "+03:00", ZonedDateTime.ofInstant(Instant.parse("2024-07-20T17:00:00Z"), ZoneId.of("+03:00"))));
    }

    @Test
    void testToZonedDateTime_ConvertsOffsetDateTimeToZonedDateTimeWithTargetZone() {
        // GIVEN
        OffsetDateTime offsetDateTime = OffsetDateTime.of(// year
        2023, // month
        5, // day
        10, // hour
        15, // minute
        30, // second
        45, // nano
        123_456_789, // original offset +02:00
        ZoneOffset.ofHours(2));
        // WHEN
        ZonedDateTime result = OffsetDateTimeConversions.toZonedDateTime(offsetDateTime, mockConverter);
        // THEN
        // The instant (point on the timeline) must be unchanged.
        assertEquals(offsetDateTime.toInstant(), result.toInstant(), "The instant should be preserved after conversion.");
        // The zone must be the one supplied by ConverterOptions (UTC in this test).
        assertEquals(ZoneId.of("UTC"), result.getZone(), "The resulting ZonedDateTime should use the ZoneId from ConverterOptions.");
    }

    @Test
    void testToZonedDateTime_NullInputThrowsNullPointerException() {
        // GIVEN
        Object nullInput = null;
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> OffsetDateTimeConversions.toZonedDateTime(nullInput, mockConverter), "Passing a null source should result in a NullPointerException.");
    }

    @ParameterizedTest(name = "[{index}] {0} → zone \"{1}\"")
    @MethodSource("successfulConversionProvider")
    void testToZonedDateTime_SuccessfulConversions(OffsetDateTime source, String targetZoneIdString, ZonedDateTime expected) {
        // GIVEN – configure the mock to return the required ZoneId
        ZoneId targetZone = ZoneId.of(targetZoneIdString);
        when(mockOptions.getZoneId()).thenReturn(targetZone);
        // WHEN
        ZonedDateTime actual = OffsetDateTimeConversions.toZonedDateTime(source, mockConverter);
        // THEN – the instant must be identical and the zone must be the one supplied
        assertEquals(expected.toInstant(), actual.toInstant(), "Instant (timeline point) must be preserved.");
        assertEquals(expected.getZone(), actual.getZone(), "Resulting ZonedDateTime must use the ZoneId supplied by ConverterOptions.");
        // Also verify that the local date‑time representation matches expectations
        assertEquals(expected.toLocalDateTime(), actual.toLocalDateTime(), "Local date‑time after conversion should match expected value.");
    }

    @Test
    void testToZonedDateTime_NullFromThrowsNullPointerException() {
        // GIVEN
        Object nullFrom = null;
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> OffsetDateTimeConversions.toZonedDateTime(nullFrom, mockConverter), "A null 'from' argument should cause NullPointerException.");
    }

    @Test
    void testToZonedDateTime_NonOffsetDateTimeThrowsClassCastException() {
        // GIVEN – a type that is not OffsetDateTime
        LocalDateTime notOffset = LocalDateTime.of(2023, 1, 1, 10, 0);
        // WHEN / THEN
        assertThrows(ClassCastException.class, () -> OffsetDateTimeConversions.toZonedDateTime(notOffset, mockConverter), "Passing a non‑OffsetDateTime should result in ClassCastException.");
    }

    @Test
    void testToZonedDateTime_NullConverterThrowsNullPointerException() {
        // GIVEN
        OffsetDateTime source = OffsetDateTime.now();
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> OffsetDateTimeConversions.toZonedDateTime(source, null), "A null Converter should cause NullPointerException when getOptions() is invoked.");
    }

    @Test
    void testToZonedDateTime_ConverterReturnsNullOptionsThrowsNullPointerException() {
        // GIVEN
        OffsetDateTime source = OffsetDateTime.now();
        // options are null
        when(mockConverter.getOptions()).thenReturn(null);
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> OffsetDateTimeConversions.toZonedDateTime(source, mockConverter), "If Converter.getOptions() returns null, a NullPointerException should be thrown.");
    }

    @Test
    void testToZonedDateTime_OptionsReturnNullZoneIdThrowsNullPointerException() {
        // GIVEN
        OffsetDateTime source = OffsetDateTime.now();
        // zoneId is null
        when(mockOptions.getZoneId()).thenReturn(null);
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> OffsetDateTimeConversions.toZonedDateTime(source, mockConverter), "If ConverterOptions.getZoneId() returns null, atZone(null) throws NPE.");
    }

    @Test
    void testToZonedDateTime_EmptyZoneIdStringThrowsDateTimeException() {
        // GIVEN
        OffsetDateTime source = OffsetDateTime.now();
        // Simulate an empty zone ID by making getZoneId() throw the exception that
        // ZoneId.of("") would throw.
        when(mockOptions.getZoneId()).thenThrow(new DateTimeException("Invalid zone ID"));
        // WHEN / THEN
        assertThrows(DateTimeException.class, () -> OffsetDateTimeConversions.toZonedDateTime(source, mockConverter), "An empty zone ID should result in DateTimeException.");
    }

    @Test
    void testToZonedDateTime_InvalidZoneIdStringThrowsDateTimeException() {
        // GIVEN
        OffsetDateTime source = OffsetDateTime.now();
        when(mockOptions.getZoneId()).thenThrow(new DateTimeException("Zone ID not found"));
        // WHEN / THEN
        assertThrows(DateTimeException.class, () -> OffsetDateTimeConversions.toZonedDateTime(source, mockConverter), "An invalid zone ID should result in DateTimeException.");
    }

    @Test
    void testToZonedDateTime_ConverterOptionsGetZoneIdThrowsIllegalArgumentException() {
        // GIVEN
        OffsetDateTime source = OffsetDateTime.now();
        when(mockOptions.getZoneId()).thenThrow(new IllegalArgumentException("Bad zone"));
        // WHEN / THEN
        assertThrows(IllegalArgumentException.class, () -> OffsetDateTimeConversions.toZonedDateTime(source, mockConverter), "If getZoneId() throws IllegalArgumentException it should propagate.");
    }

    @Test
    void testToZonedDateTime_ConverterGetOptionsThrowsIllegalStateException() {
        // GIVEN
        OffsetDateTime source = OffsetDateTime.now();
        when(mockConverter.getOptions()).thenThrow(new IllegalStateException("Options unavailable"));
        // WHEN / THEN
        assertThrows(IllegalStateException.class, () -> OffsetDateTimeConversions.toZonedDateTime(source, mockConverter), "If Converter.getOptions() throws, the exception must propagate.");
    }

    @Test
    void testToZonedDateTime_IncompatibleTemporalSubclassThrowsClassCastException() {
        // GIVEN
        LocalDate notOffset = LocalDate.of(2023, 5, 10);
        // WHEN / THEN
        assertThrows(ClassCastException.class, () -> OffsetDateTimeConversions.toZonedDateTime(notOffset, mockConverter), "Passing a LocalDate (subclass of Temporal) should cause ClassCastException.");
    }
}
