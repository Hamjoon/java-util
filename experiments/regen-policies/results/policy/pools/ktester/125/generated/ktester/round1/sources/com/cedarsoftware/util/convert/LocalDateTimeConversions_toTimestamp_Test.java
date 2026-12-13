package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.sql.Timestamp;
import java.time.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.time.format.DateTimeParseException;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.ParameterizedTest;

@ExtendWith(MockitoExtension.class)
// allow stubs that are not used
@MockitoSettings(strictness = Strictness.LENIENT)
class LocalDateTimeConversions_toTimestamp_Test {

    @Mock
    private Converter converter; // mock of the Converter used by the method

    @Mock
    private ConverterOptions options; // mock of the ConverterOptions returned by converter.getOptions()

    @BeforeEach
    void setupBeforeEach() {
        // Every test will use the same mock behaviour: the converter returns the mocked options
        // Use lenient stubbing so that tests which never touch this stub do not fail.
        lenient().when(converter.getOptions()).thenReturn(options);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset mock interactions to avoid cross‑test interference
        clearInvocations(converter, options);
    }

    /* --------------------------------------------------------------
     * Helper to configure the mock converter to return a specific ZoneId.
     * -------------------------------------------------------------- */
    private void configureConverterWithZone(ZoneId zone) {
        // Lenient stub – some tests throw before the stub is consulted.
        lenient().when(options.getZoneId()).thenReturn(zone);
    }

    private static Stream<Arguments> normalConversionProvider() {
        return Stream.of(
                // Standard UTC conversion with nanoseconds
                Arguments.of(
                        LocalDateTime.of(2023, 5, 10, 15, 30, 45, 123_456_789),
                        ZoneId.of("UTC"),
                        Timestamp.valueOf("2023-05-10 15:30:45.123456789"),
                        "Converts a standard LocalDateTime to a Timestamp using UTC zone."
                ),
                // Non‑UTC zone (America/New_York) – offset -04 at this date
                Arguments.of(
                        LocalDateTime.of(2023, 5, 10, 15, 30, 45, 0),
                        ZoneId.of("America/New_York"),
                        Timestamp.from(LocalDateTime.of(2023, 5, 10, 15, 30, 45)
                                .atZone(ZoneId.of("America/New_York")).toInstant()),
                        "Converts a LocalDateTime using a non‑UTC zone (America/New_York)."
                ),
                // Epoch start
                Arguments.of(
                        LocalDateTime.of(1970, 1, 1, 0, 0, 0, 0),
                        ZoneId.of("UTC"),
                        new Timestamp(0L),
                        "Edge case: epoch start with UTC zone."
                ),
                // Maximum supported LocalDateTime (year 9999)
                Arguments.of(
                        LocalDateTime.of(9999, 12, 31, 23, 59, 59, 999_999_999),
                        ZoneId.of("UTC"),
                        Timestamp.from(LocalDateTime.of(9999, 12, 31, 23, 59, 59, 999_999_999)
                                .atZone(ZoneId.of("UTC")).toInstant()),
                        "Maximum supported LocalDateTime value."
                )
        );
    }

    private static Stream<Arguments> preEpochProvider() {
        return Stream.of(
                Arguments.of(
                        LocalDateTime.of(1965, 7, 20, 12, 0, 0, 0),
                        ZoneOffset.ofHours(-5),
                        Timestamp.from(LocalDateTime.of(1965, 7, 20, 12, 0, 0)
                                .atZone(ZoneOffset.ofHours(-5)).toInstant()),
                        "Pre‑epoch LocalDateTime with a fixed negative offset."
                )
        );
    }

    private static Stream<Arguments> zoneOffsetVariationsProvider() {
        return Stream.of(
                // Europe/Paris (CEST, UTC+02) in summer
                Arguments.of(
                        LocalDateTime.of(2023, 5, 10, 15, 30, 45, 123_456_789),
                        ZoneId.of("Europe/Paris"),
                        Timestamp.from(LocalDateTime.of(2023, 5, 10, 15, 30, 45, 123_456_789)
                                .atZone(ZoneId.of("Europe/Paris")).toInstant()),
                        "European zone (Europe/Paris) during summer (UTC+02)."
                ),
                // Leap‑year date with fixed +01:00 offset
                Arguments.of(
                        LocalDateTime.of(2000, 2, 29, 23, 59, 59, 999_999_999),
                        ZoneOffset.ofHours(1),
                        Timestamp.from(LocalDateTime.of(2000, 2, 29, 23, 59, 59, 999_999_999)
                                .atZone(ZoneOffset.ofHours(1)).toInstant()),
                        "Leap‑year date with a fixed +01:00 offset."
                )
        );
    }

    private static Stream<Arguments> dstTransitionProvider() {
        return Stream.of(
                // Fall‑back ambiguous time (earlier offset, EDT UTC‑04)
                Arguments.of(
                        LocalDateTime.of(2021, 11, 7, 1, 30, 0, 0),
                        ZoneId.of("America/New_York"),
                        Timestamp.from(LocalDateTime.of(2021, 11, 7, 1, 30, 0)
                                .atZone(ZoneId.of("America/New_York")).toInstant()),
                        "Ambiguous time during fall‑back DST transition (America/New_York)."
                ),
                // Spring‑forward non‑existent time (shifted forward to EDT)
                Arguments.of(
                        LocalDateTime.of(2021, 3, 14, 2, 30, 0, 0),
                        ZoneId.of("America/New_York"),
                        Timestamp.from(LocalDateTime.of(2021, 3, 14, 2, 30, 0)
                                .atZone(ZoneId.of("America/New_York")).toInstant()),
                        "Non‑existent time during spring‑forward DST transition (America/New_York)."
                )
        );
    }

    @Test
    void toTimestamp_WithUtcZone_ReturnsCorrectTimestamp() {
        // given
        LocalDateTime ldt = LocalDateTime.of(2023, Month.JANUARY, 2, 15, 30, 45);
        ZoneId utc = ZoneOffset.UTC;
        when(options.getZoneId()).thenReturn(utc);
        // when
        Timestamp result = LocalDateTimeConversions.toTimestamp(ldt, converter);
        // then
        Timestamp expected = Timestamp.from(ldt.atZone(utc).toInstant());
        assertEquals(expected, result, "Timestamp should match the instant produced from UTC zone");
    }

    @Test
    void toTimestamp_WithNonUtcZone_ReturnsCorrectTimestamp() {
        // given
        LocalDateTime ldt = LocalDateTime.of(2021, Month.JUNE, 15, 8, 0, 0);
        ZoneId newYork = ZoneId.of("America/New_York");
        when(options.getZoneId()).thenReturn(newYork);
        // when
        Timestamp result = LocalDateTimeConversions.toTimestamp(ldt, converter);
        // then
        Timestamp expected = Timestamp.from(ldt.atZone(newYork).toInstant());
        assertEquals(expected, result, "Timestamp should reflect the New York zone offset");
    }

    @Test
    void toTimestamp_NullLocalDateTime_ThrowsNullPointerException() {
        // given
        when(options.getZoneId()).thenReturn(ZoneOffset.UTC);
        // when / then
        assertThrows(NullPointerException.class,
                () -> LocalDateTimeConversions.toTimestamp(null, converter),
                "Calling toTimestamp with a null LocalDateTime should throw NPE");
    }

    @Test
    void toTimestamp_WrongSourceType_ThrowsClassCastException() {
        // given
        String notALocalDateTime = "2023-01-01T00:00:00";
        when(options.getZoneId()).thenReturn(ZoneOffset.UTC);
        // when / then
        assertThrows(ClassCastException.class,
                () -> LocalDateTimeConversions.toTimestamp(notALocalDateTime, converter),
                "Passing a non‑LocalDateTime object should result in ClassCastException");
    }

    /* --------------------------------------------------------------
     * Normal conversions
     * -------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("normalConversionProvider")
    void toTimestamp_NormalConversions(LocalDateTime ldt, ZoneId zone, Timestamp expected, String description) {
        configureConverterWithZone(zone);
        Timestamp result = LocalDateTimeConversions.toTimestamp(ldt, converter);
        assertEquals(expected, result, description);
    }

    @Test
    void toTimestamp_NullConverter_ThrowsNullPointerException() {
        // converter itself is null – method should NPE when trying to call getOptions()
        assertThrows(NullPointerException.class,
                () -> LocalDateTimeConversions.toTimestamp(LocalDateTime.now(), null),
                "Passing a null Converter should throw NullPointerException.");
    }

    @Test
    void toTimestamp_ConverterWithNullZone_ThrowsNullPointerException() {
        // options returns null ZoneId
        when(converter.getOptions()).thenReturn(options);
        when(options.getZoneId()).thenReturn(null);
        assertThrows(NullPointerException.class,
                () -> LocalDateTimeConversions.toTimestamp(LocalDateTime.now(), converter),
                "ConverterOptions returning null ZoneId should cause NPE.");
    }

    /* --------------------------------------------------------------
     * Pre‑epoch dates
     * -------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("preEpochProvider")
    void toTimestamp_PreEpochDates(LocalDateTime ldt, ZoneId zone, Timestamp expected, String description) {
        configureConverterWithZone(zone);
        Timestamp result = LocalDateTimeConversions.toTimestamp(ldt, converter);
        assertEquals(expected, result, description);
    }

    /* --------------------------------------------------------------
     * Zone offset variations
     * -------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("zoneOffsetVariationsProvider")
    void toTimestamp_ZoneOffsetVariations(LocalDateTime ldt, ZoneId zone, Timestamp expected, String description) {
        configureConverterWithZone(zone);
        Timestamp result = LocalDateTimeConversions.toTimestamp(ldt, converter);
        assertEquals(expected, result, description);
    }

    /* --------------------------------------------------------------
     * Daylight Saving Time transitions
     * -------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("dstTransitionProvider")
    void toTimestamp_DstTransitions(LocalDateTime ldt, ZoneId zone, Timestamp expected, String description) {
        configureConverterWithZone(zone);
        Timestamp result = LocalDateTimeConversions.toTimestamp(ldt, converter);
        assertEquals(expected, result, description);
    }

    /* --------------------------------------------------------------
     * Invalid source type
     * -------------------------------------------------------------- */
    @Test
    void toTimestamp_InvalidSourceType_ThrowsClassCastException() {
        configureConverterWithZone(ZoneOffset.UTC);
        // wrong type
        Object notALocalDateTime = Instant.now();
        assertThrows(ClassCastException.class,
                () -> LocalDateTimeConversions.toTimestamp(notALocalDateTime, converter),
                "Passing a non‑LocalDateTime object should throw ClassCastException.");
    }

    /* --------------------------------------------------------------
     * Converter options null
     * -------------------------------------------------------------- */
    @Test
    void toTimestamp_ConverterOptionsNull_ThrowsNullPointerException() {
        // Mock converter to return null options
        when(converter.getOptions()).thenReturn(null);
        LocalDateTime ldt = LocalDateTime.now();
        assertThrows(NullPointerException.class,
                () -> LocalDateTimeConversions.toTimestamp(ldt, converter),
                "Null ConverterOptions should cause NullPointerException.");
    }

    /* --------------------------------------------------------------
     * Instant overflow (date far beyond supported range)
     * -------------------------------------------------------------- */
    @Test
    void toTimestamp_InstantOverflow_ThrowsDateTimeException() {
        configureConverterWithZone(ZoneOffset.UTC);
        // The creation of the out‑of‑range LocalDateTime is performed inside the lambda
        // so that the exception is captured by assertThrows.
        assertThrows(DateTimeException.class, () -> {
            LocalDateTime farFuture = LocalDateTime.of(1_000_000_000, 1, 1, 0, 0, 0, 0);
            LocalDateTimeConversions.toTimestamp(farFuture, converter);
        }, "Conversion of a far‑future LocalDateTime should throw DateTimeException due to overflow.");
    }
}