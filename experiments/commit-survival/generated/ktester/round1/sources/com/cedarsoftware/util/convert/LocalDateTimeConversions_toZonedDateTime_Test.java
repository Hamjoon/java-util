package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.time.*;
import java.util.stream.Stream;
import static org.junit.jupiter.params.provider.Arguments.arguments;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

@ExtendWith(MockitoExtension.class)
// allow stubbings that are not used in every test
@MockitoSettings(strictness = Strictness.LENIENT)
class LocalDateTimeConversions_toZonedDateTime_Test {

    @Mock
    private Converter mockConverter;

    @Mock
    private ConverterOptions mockOptions;

    private AutoCloseable mocks;

    @BeforeEach
    void setupBeforeEach() {
        // Initialise @Mock fields.
        mocks = MockitoAnnotations.openMocks(this);
        // Configure the mock conversion chain: converter -> options -> zoneId.
        when(mockConverter.getOptions()).thenReturn(mockOptions);
        when(mockOptions.getZoneId()).thenReturn(ZoneId.of("UTC"));
    }

    @AfterEach
    void teardownAfterEach() throws Exception {
        // Release mock resources.
        mocks.close();
    }

    /**
     * Provides the successful test data defined in the JSON specification.
     */
    private static Stream<org.junit.jupiter.params.provider.Arguments> successfulConversionProvider() {
        return Stream.of(arguments(LocalDateTime.of(2023, 5, 10, 15, 30, 0), ZoneId.of("America/New_York")), // ZoneOffset implements ZoneId
        arguments(LocalDateTime.of(2000, 1, 1, 0, 0), ZoneOffset.UTC));
    }

    @Test
    void toZonedDateTime_convertsLocalDateTimeUsingConverterZoneId() {
        // GIVEN
        LocalDateTime source = LocalDateTime.of(2023, 5, 10, 15, 30, 45);
        ZonedDateTime expected = ZonedDateTime.of(source, ZoneId.of("UTC"));
        // WHEN
        ZonedDateTime result = LocalDateTimeConversions.toZonedDateTime(source, mockConverter);
        // THEN
        assertEquals(expected, result, "The ZonedDateTime should be created with the same LocalDateTime and the zone from ConverterOptions.");
    }

    @Test
    void toZonedDateTime_throwsClassCastExceptionWhenSourceIsNotLocalDateTime() {
        // GIVEN
        Object notALocalDateTime = "2023-05-10T15:30:45";
        // WHEN / THEN
        assertThrows(ClassCastException.class, () -> LocalDateTimeConversions.toZonedDateTime(notALocalDateTime, mockConverter), "A ClassCastException should be thrown when the source object is not a LocalDateTime.");
    }

    /**
     * Verify that a {@link LocalDateTime} is converted to a {@link ZonedDateTime}
     * using the {@link ZoneId} supplied by the {@link ConverterOptions}.
     */
    @ParameterizedTest(name = "[{index}] from={0}, zoneId={1}")
    @MethodSource("successfulConversionProvider")
    void toZonedDateTime_successfulConversion(LocalDateTime from, ZoneId zoneId) {
        // GIVEN – customise the mock to return the required zoneId
        when(mockOptions.getZoneId()).thenReturn(zoneId);
        ZonedDateTime expected = ZonedDateTime.of(from, zoneId);
        // WHEN
        ZonedDateTime result = LocalDateTimeConversions.toZonedDateTime(from, mockConverter);
        // THEN
        assertEquals(expected, result, "The ZonedDateTime should preserve the LocalDateTime and apply the supplied ZoneId.");
    }

    @Test
    void toZonedDateTime_nullFrom_throwsNullPointerException() {
        // GIVEN – a null source object
        Object from = null;
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> LocalDateTimeConversions.toZonedDateTime(from, mockConverter), "Casting null to LocalDateTime yields null, and ZonedDateTime.of(null, zone) should throw NPE.");
    }

    @Test
    void toZonedDateTime_nonLocalDateTime_throwsClassCastException() {
        // GIVEN – a source that is not a LocalDateTime
        Object from = "2023-05-10T15:30:00";
        // WHEN / THEN
        assertThrows(ClassCastException.class, () -> LocalDateTimeConversions.toZonedDateTime(from, mockConverter), "A ClassCastException should be thrown when the source object is not a LocalDateTime.");
    }

    @Test
    void toZonedDateTime_nullConverter_throwsNullPointerException() {
        // GIVEN – a valid LocalDateTime but a null converter
        LocalDateTime from = LocalDateTime.of(2023, 5, 10, 15, 30, 0);
        Converter converter = null;
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> LocalDateTimeConversions.toZonedDateTime(from, converter), "Calling getOptions() on a null converter should throw NPE.");
    }

    @Test
    void toZonedDateTime_converterOptionsNull_throwsNullPointerException() {
        // GIVEN – converter returns null options
        LocalDateTime from = LocalDateTime.of(2023, 5, 10, 15, 30, 0);
        // override default
        when(mockConverter.getOptions()).thenReturn(null);
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> LocalDateTimeConversions.toZonedDateTime(from, mockConverter), "Invoking getZoneId() on null options should throw NPE.");
    }

    @Test
    void toZonedDateTime_optionsZoneIdNull_throwsNullPointerException() {
        // GIVEN – options return a null ZoneId
        LocalDateTime from = LocalDateTime.of(2023, 5, 10, 15, 30, 0);
        // override default
        when(mockOptions.getZoneId()).thenReturn(null);
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> LocalDateTimeConversions.toZonedDateTime(from, mockConverter), "ZonedDateTime.of(ldt, null) should throw NPE.");
    }
}
