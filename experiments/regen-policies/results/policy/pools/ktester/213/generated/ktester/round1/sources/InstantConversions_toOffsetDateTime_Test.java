package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.TimeZone;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.time.*;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class InstantConversions_toOffsetDateTime_Test {

    @Mock
    private Converter mockConverter;

    @Mock
    private ConverterOptions mockOptions;

    private static final TimeZone FIXED_TIME_ZONE = TimeZone.getTimeZone("GMT+02:00");

    @BeforeEach
    void setupBeforeEach() {
        // Configure the mock converter to return a mock options object,
        // which in turn returns a fixed TimeZone with a known offset.
        when(mockConverter.getOptions()).thenReturn(mockOptions);
        when(mockOptions.getTimeZone()).thenReturn(FIXED_TIME_ZONE);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset mocks after each test to avoid interaction leakage.
        reset(mockConverter, mockOptions);
    }

    private static Stream<Arguments> validConversionProvider() {
        return Stream.of(// UTC (offset 0)
        Arguments.of("UTC time‑zone (offset 0)", Instant.ofEpochSecond(0), TimeZone.getTimeZone("UTC"), OffsetDateTime.ofInstant(Instant.ofEpochSecond(0), ZoneOffset.UTC)), // +01:00
        Arguments.of("Positive hour offset (+01:00)", Instant.ofEpochSecond(3600), TimeZone.getTimeZone("GMT+01:00"), OffsetDateTime.ofInstant(Instant.ofEpochSecond(3600), ZoneOffset.ofHours(1))), // -02:00
        Arguments.of("Negative hour offset (‑02:00)", Instant.ofEpochSecond(-3600), TimeZone.getTimeZone("GMT-02:00"), OffsetDateTime.ofInstant(Instant.ofEpochSecond(-3600), ZoneOffset.ofHours(-2))), // +05:30 (half‑hour)
        Arguments.of("Non‑hourly offset (+05:30)", Instant.ofEpochSecond(0), TimeZone.getTimeZone("GMT+05:30"), OffsetDateTime.ofInstant(Instant.ofEpochSecond(0), ZoneOffset.ofHoursMinutes(5, 30))));
    }

    private static Stream<Arguments> extremeOffsetProvider() {
        return Stream.of(Arguments.of("Maximum positive offset (+18:00)", Instant.ofEpochSecond(0), TimeZone.getTimeZone("GMT+18:00"), OffsetDateTime.ofInstant(Instant.ofEpochSecond(0), ZoneOffset.ofHours(18))), Arguments.of("Maximum negative offset (‑18:00)", Instant.ofEpochSecond(0), TimeZone.getTimeZone("GMT-18:00"), OffsetDateTime.ofInstant(Instant.ofEpochSecond(0), ZoneOffset.ofHours(-18))));
    }

    private static Stream<Arguments> largeInstantProvider() {
        return Stream.of(Arguments.of("Very large positive instant with UTC", Instant.ofEpochSecond(Long.MAX_VALUE / 1000), TimeZone.getTimeZone("UTC"), OffsetDateTime.ofInstant(Instant.ofEpochSecond(Long.MAX_VALUE / 1000), ZoneOffset.UTC)), Arguments.of("Very large negative instant with +02:00", Instant.ofEpochSecond(Long.MIN_VALUE / 1000), TimeZone.getTimeZone("GMT+02:00"), OffsetDateTime.ofInstant(Instant.ofEpochSecond(Long.MIN_VALUE / 1000), ZoneOffset.ofHours(2))));
    }

    private static Stream<Arguments> invalidOffsetProvider() {
        return Stream.of(Arguments.of("Offset +19:00 exceeds maximum ZoneOffset", Instant.ofEpochSecond(0), TimeZone.getTimeZone("GMT+19:00")), Arguments.of("Offset -19:00 exceeds minimum ZoneOffset", Instant.ofEpochSecond(0), TimeZone.getTimeZone("GMT-19:00")));
    }

    @Test
    void toOffsetDateTime_WithInstantAndFixedTimeZone_ReturnsCorrectOffsetDateTime() {
        // GIVEN
        Instant instant = Instant.parse("2023-01-01T12:34:56Z");
        // Expected offset is +02:00 (7200 seconds)
        ZoneOffset expectedOffset = ZoneOffset.ofHours(2);
        OffsetDateTime expected = instant.atOffset(expectedOffset);
        // WHEN
        OffsetDateTime actual = InstantConversions.toOffsetDateTime(instant, mockConverter);
        // THEN
        assertNotNull(actual, "Resulting OffsetDateTime should not be null");
        assertEquals(expected, actual, "OffsetDateTime should match the instant with the expected zone offset");
        // Verify interactions
        verify(mockConverter).getOptions();
        verify(mockOptions).getTimeZone();
    }

    @Test
    void toOffsetDateTime_WithNonInstantInput_ThrowsClassCastException() {
        // GIVEN
        Object notAnInstant = "2023-01-01T12:34:56Z";
        // WHEN / THEN
        assertThrows(ClassCastException.class, () -> InstantConversions.toOffsetDateTime(notAnInstant, mockConverter), "A non‑Instant input should cause a ClassCastException");
        // Verify that the converter was still consulted for the time zone before the cast fails
        verify(mockConverter).getOptions();
        verify(mockOptions).getTimeZone();
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("validConversionProvider")
    void toOffsetDateTime_ValidConversions(String description, Instant instant, TimeZone tz, OffsetDateTime expected) {
        // GIVEN
        when(mockOptions.getTimeZone()).thenReturn(tz);
        // WHEN
        OffsetDateTime actual = InstantConversions.toOffsetDateTime(instant, mockConverter);
        // THEN
        assertEquals(expected, actual, description);
        verify(mockConverter).getOptions();
        verify(mockOptions).getTimeZone();
    }

    @Test
    void toOffsetDateTime_NullFrom_ThrowsNullPointerException() {
        // GIVEN
        Object nullFrom = null;
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> InstantConversions.toOffsetDateTime(nullFrom, mockConverter), "A null 'from' should result in NPE when calling instant.atOffset(...).");
        verify(mockConverter).getOptions();
        verify(mockOptions).getTimeZone();
    }

    @Test
    void toOffsetDateTime_NullConverter_ThrowsNullPointerException() {
        // GIVEN
        Instant instant = Instant.now();
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> InstantConversions.toOffsetDateTime(instant, null), "A null Converter should cause NPE when the method accesses getOptions().");
    }

    @Test
    void toOffsetDateTime_NullOptions_ThrowsNullPointerException() {
        // GIVEN
        Instant instant = Instant.now();
        // options are null
        when(mockConverter.getOptions()).thenReturn(null);
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> InstantConversions.toOffsetDateTime(instant, mockConverter), "Null Options should cause NPE when getTimeZone() is invoked.");
        verify(mockConverter).getOptions();
    }

    @Test
    void toOffsetDateTime_NullTimeZone_ThrowsNullPointerException() {
        // GIVEN
        Instant instant = Instant.now();
        // time zone is null
        when(mockOptions.getTimeZone()).thenReturn(null);
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> InstantConversions.toOffsetDateTime(instant, mockConverter), "Null TimeZone should cause NPE when getOffset(...) is called.");
        verify(mockConverter).getOptions();
        verify(mockOptions).getTimeZone();
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("extremeOffsetProvider")
    void toOffsetDateTime_ExtremeOffsets(String description, Instant instant, TimeZone tz, OffsetDateTime expected) {
        when(mockOptions.getTimeZone()).thenReturn(tz);
        OffsetDateTime actual = InstantConversions.toOffsetDateTime(instant, mockConverter);
        assertEquals(expected, actual, description);
        verify(mockConverter).getOptions();
        verify(mockOptions).getTimeZone();
    }

    @Test
    void toOffsetDateTime_DstZone_UsesCurrentSystemOffset() {
        // GIVEN
        // 1970‑01‑01T00:00Z
        Instant epochInstant = Instant.ofEpochSecond(0);
        TimeZone nyZone = TimeZone.getTimeZone("America/New_York");
        when(mockOptions.getTimeZone()).thenReturn(nyZone);
        // Compute the offset that the implementation will use (based on now)
        int currentOffsetMs = nyZone.getOffset(System.currentTimeMillis());
        ZoneOffset currentOffset = ZoneOffset.ofTotalSeconds(currentOffsetMs / 1000);
        OffsetDateTime expected = epochInstant.atOffset(currentOffset);
        // WHEN
        OffsetDateTime actual = InstantConversions.toOffsetDateTime(epochInstant, mockConverter);
        // THEN
        assertEquals(expected, actual, "The method should apply the current NY offset (may be -05:00 or -04:00 depending on DST).");
        verify(mockConverter).getOptions();
        verify(mockOptions).getTimeZone();
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("largeInstantProvider")
    void toOffsetDateTime_LargeInstants(String description, Instant instant, TimeZone tz, OffsetDateTime expected) {
        when(mockOptions.getTimeZone()).thenReturn(tz);
        OffsetDateTime actual = InstantConversions.toOffsetDateTime(instant, mockConverter);
        assertEquals(expected, actual, description);
        verify(mockConverter).getOptions();
        verify(mockOptions).getTimeZone();
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("invalidOffsetProvider")
    void toOffsetDateTime_InvalidTimeZoneOffset_ThrowsDateTimeException(String description, Instant instant, TimeZone tz) {
        when(mockOptions.getTimeZone()).thenReturn(tz);
        // The method should attempt to create a ZoneOffset that is out of range → DateTimeException
        assertThrows(DateTimeException.class, () -> InstantConversions.toOffsetDateTime(instant, mockConverter), description);
        verify(mockConverter).getOptions();
        verify(mockOptions).getTimeZone();
    }
}
