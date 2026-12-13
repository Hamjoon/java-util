package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.junit.jupiter.MockitoExtension;
import java.sql.Timestamp;
import java.time.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.Date;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class LocalDateTimeConversions_toTimestamp_Test {

    @Mock
    private Converter mockConverter;

    @Mock
    private ConverterOptions mockOptions;

    @BeforeEach
    void setupBeforeEach() {
        // Initialise mocks (handled by MockitoExtension) and stub common behaviour
        when(mockConverter.getOptions()).thenReturn(mockOptions);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset mock interactions to avoid cross‑test interference
        reset(mockConverter, mockOptions);
    }

    private static Stream<Arguments> validConversionProvider() {
        return Stream.of(// Standard UTC conversion
        Arguments.of("Standard conversion – UTC", LocalDateTime.of(2023, 5, 10, 15, 30, 45), ZoneId.of("UTC"), Timestamp.from(LocalDateTime.of(2023, 5, 10, 15, 30, 45).atZone(ZoneId.of("UTC")).toInstant())), // Non‑UTC zone (America/New_York, offset -04:00 at that date)
        Arguments.of("Non‑UTC conversion – New York (UTC‑4)", LocalDateTime.of(2023, 5, 10, 15, 30, 45), ZoneId.of("America/New_York"), Timestamp.from(LocalDateTime.of(2023, 5, 10, 15, 30, 45).atZone(ZoneId.of("America/New_York")).toInstant())), // Asia/Kolkata (+05:30) – midnight local becomes previous day 18:30 UTC
        Arguments.of("Zone offset – Asia/Kolkata", LocalDateTime.of(2023, 1, 1, 0, 0, 0), ZoneId.of("Asia/Kolkata"), Timestamp.from(LocalDateTime.of(2023, 1, 1, 0, 0, 0).atZone(ZoneId.of("Asia/Kolkata")).toInstant())), // Europe/Paris summer (CEST, +02:00)
        Arguments.of("Zone offset – Europe/Paris summer", LocalDateTime.of(2023, 7, 1, 12, 0, 0), ZoneId.of("Europe/Paris"), Timestamp.from(LocalDateTime.of(2023, 7, 1, 12, 0, 0).atZone(ZoneId.of("Europe/Paris")).toInstant())), // DST spring‑forward gap (America/New_York) – Java resolves to later offset
        Arguments.of("DST spring‑forward – New York gap", LocalDateTime.of(2023, 3, 12, 2, 30, 0), ZoneId.of("America/New_York"), Timestamp.from(LocalDateTime.of(2023, 3, 12, 2, 30, 0).atZone(ZoneId.of("America/New_York")).toInstant())), // DST fall‑back – earlier offset is chosen
        Arguments.of("DST fall‑back – New York repeat hour", LocalDateTime.of(2023, 11, 5, 1, 30, 0), ZoneId.of("America/New_York"), Timestamp.from(LocalDateTime.of(2023, 11, 5, 1, 30, 0).atZone(ZoneId.of("America/New_York")).toInstant())), // Unix epoch
        Arguments.of("Epoch start – UTC", LocalDateTime.of(1970, 1, 1, 0, 0, 0), ZoneId.of("UTC"), Timestamp.from(LocalDateTime.of(1970, 1, 1, 0, 0, 0).atZone(ZoneId.of("UTC")).toInstant())), // Far‑future date
        Arguments.of("Far‑future date – UTC", LocalDateTime.of(9999, 12, 31, 23, 59, 59), ZoneId.of("UTC"), Timestamp.from(LocalDateTime.of(9999, 12, 31, 23, 59, 59).atZone(ZoneId.of("UTC")).toInstant())), // Pre‑epoch negative instant
        Arguments.of("Pre‑epoch date – UTC", LocalDateTime.of(1969, 12, 31, 23, 59, 59), ZoneId.of("UTC"), Timestamp.from(LocalDateTime.of(1969, 12, 31, 23, 59, 59).atZone(ZoneId.of("UTC")).toInstant())));
    }

    private static Stream<Arguments> invalidInputProvider() {
        return Stream.of(// from == null
        Arguments.of("Null source object", null, mockConverterForZone(ZoneId.of("UTC")), NullPointerException.class), // converter == null
        Arguments.of("Null converter", LocalDateTime.of(2023, 5, 10, 15, 30, 45), null, NullPointerException.class), // converter.getOptions() == null
        Arguments.of("Converter with null Options", LocalDateTime.of(2023, 5, 10, 15, 30, 45), mockConverterWithNullOptions(), NullPointerException.class), // Options.zoneId == null
        Arguments.of("Options with null ZoneId", LocalDateTime.of(2023, 5, 10, 15, 30, 45), mockConverterForZone(null), NullPointerException.class));
    }

    private static Stream<Arguments> classCastProvider() {
        return Stream.of(Arguments.of("String source cannot be cast", "2023-05-10T15:30:45", ZoneId.of("UTC")), Arguments.of("java.util.Date source cannot be cast", new Date(), ZoneId.of("UTC")));
    }

    /**
     * Creates a mock Converter that returns a mock ConverterOptions whose
     * getZoneId() returns the supplied zoneId (may be null).
     */
    private static Converter mockConverterForZone(ZoneId zoneId) {
        Converter conv = mock(Converter.class);
        ConverterOptions opts = mock(ConverterOptions.class);
        when(conv.getOptions()).thenReturn(opts);
        when(opts.getZoneId()).thenReturn(zoneId);
        return conv;
    }

    /**
     * Creates a mock Converter whose getOptions() returns null.
     */
    private static Converter mockConverterWithNullOptions() {
        Converter conv = mock(Converter.class);
        when(conv.getOptions()).thenReturn(null);
        return conv;
    }

    @Test
    @DisplayName("toTimestamp converts LocalDateTime to Timestamp using UTC zone")
    void testToTimestamp_UtcZone() {
        // given
        ZoneId utc = ZoneId.of("UTC");
        when(mockOptions.getZoneId()).thenReturn(utc);
        LocalDateTime ldt = LocalDateTime.of(2023, Month.JANUARY, 2, 15, 30, 45);
        Timestamp expected = Timestamp.from(ldt.atZone(utc).toInstant());
        // when
        Timestamp actual = LocalDateTimeConversions.toTimestamp(ldt, mockConverter);
        // then
        assertEquals(expected, actual, "Timestamp should match the expected UTC instant");
    }

    @Test
    @DisplayName("toTimestamp converts LocalDateTime to Timestamp using a non‑UTC zone")
    void testToTimestamp_NonUtcZone() {
        // given
        ZoneId newYork = ZoneId.of("America/New_York");
        when(mockOptions.getZoneId()).thenReturn(newYork);
        LocalDateTime ldt = LocalDateTime.of(2023, Month.JANUARY, 2, 15, 30, 45);
        Timestamp expected = Timestamp.from(ldt.atZone(newYork).toInstant());
        // when
        Timestamp actual = LocalDateTimeConversions.toTimestamp(ldt, mockConverter);
        // then
        assertEquals(expected, actual, "Timestamp should reflect the New York zone offset");
    }

    @Test
    @DisplayName("toTimestamp throws NullPointerException when source is null")
    void testToTimestamp_NullInputThrows() {
        // given
        when(mockOptions.getZoneId()).thenReturn(ZoneId.of("UTC"));
        // when / then
        assertThrows(NullPointerException.class, () -> LocalDateTimeConversions.toTimestamp(null, mockConverter), "Null source should cause NullPointerException");
    }

    /**
     * Valid conversions – includes standard, offset, DST and epoch cases **
     */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("validConversionProvider")
    @DisplayName("Valid LocalDateTime → Timestamp conversions")
    void testValidConversions(String description, LocalDateTime input, ZoneId zoneId, Timestamp expected) {
        when(mockOptions.getZoneId()).thenReturn(zoneId);
        Timestamp actual = LocalDateTimeConversions.toTimestamp(input, mockConverter);
        assertEquals(expected, actual, description);
    }

    /**
     * Null / invalid input scenarios **
     */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("invalidInputProvider")
    @DisplayName("Invalid inputs – expect NullPointerException")
    void testInvalidInputs(String description, Object from, Converter converter, Class<? extends Throwable> expectedException) {
        assertThrows(expectedException, () -> LocalDateTimeConversions.toTimestamp(from, converter), description);
    }

    /**
     * ClassCastException scenarios – non‑LocalDateTime inputs **
     */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("classCastProvider")
    @DisplayName("ClassCastException when source is not a LocalDateTime")
    void testClassCastExceptions(String description, Object from, ZoneId zoneId) {
        // Use a normal mockConverter that returns a non‑null zone
        Converter conv = mockConverterForZone(zoneId);
        assertThrows(ClassCastException.class, () -> LocalDateTimeConversions.toTimestamp(from, conv), description);
    }

    /**
     * Instant range overflow – exceeds java.sql.Timestamp limits **
     */
    @Test
    @DisplayName("Overflow: LocalDateTime beyond Timestamp range throws IllegalArgumentException")
    void testInstantRangeOverflow() {
        // Year far beyond the supported range of java.sql.Timestamp
        LocalDateTime huge = LocalDateTime.of(292278995, 1, 1, 0, 0, 0);
        when(mockOptions.getZoneId()).thenReturn(ZoneId.of("UTC"));
        assertThrows(IllegalArgumentException.class, () -> LocalDateTimeConversions.toTimestamp(huge, mockConverter), "Expected IllegalArgumentException for out‑of‑range instant");
    }
}
