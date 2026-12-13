package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import static org.mockito.Mockito.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import org.mockito.junit.jupiter.MockitoExtension;
import java.time.*;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class InstantConversions_toZonedDateTime_Test {

    @Mock
    private Converter mockConverter;

    @Mock
    private ConverterOptions mockOptions;

    private AutoCloseable mocks;

    @BeforeEach
    void setupBeforeEach() {
        // Initialise Mockito annotations for this test instance.
        mocks = MockitoAnnotations.openMocks(this);
    }

    @AfterEach
    void teardownAfterEach() throws Exception {
        // Release Mockito resources.
        mocks.close();
    }

    private static Stream<Arguments> provideValidInstantAndZone() {
        return Stream.of(// Normal behavior – UTC
        Arguments.of(Instant.ofEpochSecond(0), ZoneId.of("UTC")), // Normal behavior – New York (handles DST internally)
        Arguments.of(Instant.parse("2023-03-25T12:34:56Z"), ZoneId.of("America/New_York")), // Unusual fixed‑offset zones
        // +02:00
        Arguments.of(Instant.ofEpochSecond(0), ZoneOffset.ofHours(2)), // +05:45
        Arguments.of(Instant.ofEpochSecond(0), ZoneId.of("Asia/Kathmandu")), // +12:45 (DST shift)
        Arguments.of(Instant.ofEpochSecond(0), ZoneId.of("Pacific/Chatham")));
    }

    private static Stream<Arguments> provideNullSourceCases() {
        return Stream.of(// values are not used; only the null source matters
        Arguments.of(null, null));
    }

    private static Stream<Arguments> provideInvalidSourceTypes() {
        return Stream.of(// String
        Arguments.of("2023-01-01T00:00:00Z"), // java.util.Date
        Arguments.of(new java.util.Date()));
    }

    private static Stream<Arguments> provideOverflowCases() {
        return Stream.of(// Instant.MAX with +18:00 offset
        Arguments.of(Instant.MAX, ZoneOffset.ofHours(18)), // Instant.MIN with -18:00 offset
        Arguments.of(Instant.MIN, ZoneOffset.ofHours(-18)));
    }

    @Test
    void toZonedDateTime_usesConverterZoneId() {
        // GIVEN
        Instant instant = Instant.parse("2023-01-01T12:34:56Z");
        ZoneId zone = ZoneId.of("America/New_York");
        when(mockOptions.getZoneId()).thenReturn(zone);
        when(mockConverter.getOptions()).thenReturn(mockOptions);
        // WHEN
        ZonedDateTime result = InstantConversions.toZonedDateTime(instant, mockConverter);
        // THEN
        ZonedDateTime expected = instant.atZone(zone);
        assertEquals(expected, result, "The ZonedDateTime should be created using the Converter's ZoneId");
    }

    @Test
    void toZonedDateTime_withUtcZone() {
        // GIVEN
        Instant instant = Instant.now();
        ZoneId utc = ZoneId.of("UTC");
        when(mockOptions.getZoneId()).thenReturn(utc);
        when(mockConverter.getOptions()).thenReturn(mockOptions);
        // WHEN
        ZonedDateTime result = InstantConversions.toZonedDateTime(instant, mockConverter);
        // THEN
        ZonedDateTime expected = instant.atZone(utc);
        assertEquals(expected, result);
    }

    @Test
    void toZonedDateTime_nullInstant_throwsNullPointerException() {
        // GIVEN
        when(mockOptions.getZoneId()).thenReturn(ZoneId.systemDefault());
        when(mockConverter.getOptions()).thenReturn(mockOptions);
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> InstantConversions.toZonedDateTime(null, mockConverter), "Passing a null source should result in NPE because of the cast to Instant");
    }

    @Test
    void toZonedDateTime_invalidSource_throwsClassCastException() {
        // GIVEN
        Object notAnInstant = "2023-01-01T12:34:56Z";
        when(mockOptions.getZoneId()).thenReturn(ZoneId.systemDefault());
        when(mockConverter.getOptions()).thenReturn(mockOptions);
        // WHEN / THEN
        assertThrows(ClassCastException.class, () -> InstantConversions.toZonedDateTime(notAnInstant, mockConverter), "A non‑Instant source must cause a ClassCastException");
    }

    @ParameterizedTest(name = "[{index}] Instant={0}, ZoneId={1}")
    @MethodSource("provideValidInstantAndZone")
    void toZonedDateTime_validConversions(Instant instant, ZoneId zone) {
        // GIVEN
        when(mockOptions.getZoneId()).thenReturn(zone);
        when(mockConverter.getOptions()).thenReturn(mockOptions);
        // WHEN
        ZonedDateTime result = InstantConversions.toZonedDateTime(instant, mockConverter);
        // THEN
        ZonedDateTime expected = instant.atZone(zone);
        assertEquals(expected, result);
    }

    @ParameterizedTest(name = "[{index}] Null source")
    @MethodSource("provideNullSourceCases")
    void toZonedDateTime_nullSourceThrows(Instant instant, Converter converter) {
        // GIVEN – converter is already mocked to return a valid zone
        when(mockOptions.getZoneId()).thenReturn(ZoneId.of("UTC"));
        when(mockConverter.getOptions()).thenReturn(mockOptions);
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> InstantConversions.toZonedDateTime(null, mockConverter));
    }

    @Test
    void toZonedDateTime_nullConverterThrows() {
        // GIVEN a valid instant but a null converter
        Instant instant = Instant.ofEpochSecond(0);
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> InstantConversions.toZonedDateTime(instant, null), "Passing a null Converter should cause NPE when getOptions() is accessed");
    }

    @Test
    void toZonedDateTime_converterOptionsNullThrows() {
        // GIVEN
        Instant instant = Instant.ofEpochSecond(0);
        // options are null
        when(mockConverter.getOptions()).thenReturn(null);
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> InstantConversions.toZonedDateTime(instant, mockConverter), "If Converter#getOptions() returns null, a NPE should be thrown");
    }

    @Test
    void toZonedDateTime_zoneIdNullThrows() {
        // GIVEN
        Instant instant = Instant.ofEpochSecond(0);
        // zoneId is null
        when(mockOptions.getZoneId()).thenReturn(null);
        when(mockConverter.getOptions()).thenReturn(mockOptions);
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> InstantConversions.toZonedDateTime(instant, mockConverter), "A null ZoneId should cause NPE when atZone(null) is invoked");
    }

    @Test
    void toZonedDateTime_optionsThrowExceptionPropagates() {
        // GIVEN
        Instant instant = Instant.ofEpochSecond(0);
        when(mockOptions.getZoneId()).thenThrow(new IllegalStateException("boom"));
        when(mockConverter.getOptions()).thenReturn(mockOptions);
        // WHEN / THEN
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> InstantConversions.toZonedDateTime(instant, mockConverter));
        assertEquals("boom", ex.getMessage());
    }

    @ParameterizedTest(name = "[{index}] Invalid source type: {0}")
    @MethodSource("provideInvalidSourceTypes")
    void toZonedDateTime_invalidSourceThrows(Object invalidSource) {
        // GIVEN
        when(mockOptions.getZoneId()).thenReturn(ZoneId.of("UTC"));
        when(mockConverter.getOptions()).thenReturn(mockOptions);
        // WHEN / THEN
        assertThrows(ClassCastException.class, () -> InstantConversions.toZonedDateTime(invalidSource, mockConverter), "Non‑Instant source must cause a ClassCastException");
    }

    @ParameterizedTest(name = "[{index}] Overflow with Instant={0}, ZoneOffset={1}")
    @MethodSource("provideOverflowCases")
    void toZonedDateTime_overflowThrows(Instant instant, ZoneId zone) {
        // GIVEN
        when(mockOptions.getZoneId()).thenReturn(zone);
        when(mockConverter.getOptions()).thenReturn(mockOptions);
        // WHEN / THEN
        assertThrows(DateTimeException.class, () -> InstantConversions.toZonedDateTime(instant, mockConverter), "Applying extreme offset to extreme Instant should overflow");
    }
}
