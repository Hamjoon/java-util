package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import static org.mockito.Mockito.*;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.*;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.provider.Arguments;

@ExtendWith(MockitoExtension.class)
class DateConversions_toMap_Test {

    /**
     * The {@link Converter} mock used in the tests.
     */
    @Mock
    private Converter converterMock;

    /**
     * The {@link ConverterOptions} mock returned by the converter.
     */
    @Mock
    private ConverterOptions optionsMock;

    @BeforeEach
    void setupBeforeEach() {
        // Lenient stubbing – some tests do not need the converter's options,
        // but the stub is harmless for those that do.
        lenient().when(converterMock.getOptions()).thenReturn(optionsMock);
    }

    /**
     * Supplies the successful test data.
     *
     * <p>Each {@link Arguments} instance contains:
     * <ul>
     *   <li>a {@link Date} (or {@link java.sql.Timestamp}) instance, and</li>
     *   <li>a {@link ZoneId} that the mocked {@link Converter} should use.</li>
     * </ul>
     */
    private static Stream<Arguments> provideSuccessfulCases() {
        return Stream.of(// Normal scenario – epoch start, UTC
        Arguments.of(new Date(0L), ZoneId.of("UTC")), // Normal scenario – 2021‑10‑01 12:00:00Z, forced to America/New_York (UTC‑4)
        Arguments.of(new Date(1633072800000L), ZoneId.of("America/New_York")), // Timestamp (sub‑class of Date) – 2021‑06‑01 00:00:00Z, Europe/Paris (+02:00)
        Arguments.of(new java.sql.Timestamp(1622505600000L), ZoneId.of("Europe/Paris")), // Negative epoch – one day before 1970, UTC
        Arguments.of(new Date(-86400000L), ZoneId.of("UTC")), // DST start in America/New_York (2021‑03‑14 07:30 UTC => 03:30‑04:00)
        Arguments.of(new Date(1615708200000L), ZoneId.of("America/New_York")), // Millisecond‑precision test – 12.345 seconds after epoch, UTC
        Arguments.of(new Date(12345L), ZoneId.of("UTC")), // Upper bound – year 9999‑12‑31 23:59:59 UTC
        Arguments.of(new Date(253402300799000L), ZoneId.of("UTC")), // Lower bound – year 1900‑01‑01 00:00:00 UTC
        Arguments.of(new Date(-2208988800000L), ZoneId.of("UTC")));
    }

    @Test
    void toMap_returnsCorrectMapForGivenDateAndZone() {
        // GIVEN
        // 2021‑10‑01 00:00:00 UTC
        long epochMillis = 1633046400000L;
        Date date = new Date(epochMillis);
        ZoneId zoneId = ZoneId.of("UTC");
        when(optionsMock.getZoneId()).thenReturn(zoneId);
        // WHEN
        Map<String, Object> result = DateConversions.toMap(date, converterMock);
        // THEN
        assertNotNull(result, "Resulting map must not be null");
        assertEquals(4, result.size(), "Map must contain exactly four entries");
        ZonedDateTime expectedZdt = ZonedDateTime.ofInstant(date.toInstant(), zoneId);
        assertEquals(expectedZdt.toLocalDate().toString(), result.get(MapConversions.DATE), "DATE entry does not match expected local date string");
        assertEquals(expectedZdt.toLocalTime().toString(), result.get(MapConversions.TIME), "TIME entry does not match expected local time string");
        assertEquals(zoneId.toString(), result.get(MapConversions.ZONE), "ZONE entry does not match expected zone id");
        assertEquals(epochMillis, result.get(MapConversions.EPOCH_MILLIS), "EPOCH_MILLIS entry does not match the original date's epoch millis");
    }

    /**
     * Verifies that {@code DateConversions.toMap} returns a map containing
     * the expected DATE, TIME, ZONE and EPOCH_MILLIS entries for a variety of
     * input dates and zones.
     */
    @ParameterizedTest(name = "[{index}] from={0}, zone={1}")
    @MethodSource("provideSuccessfulCases")
    void toMap_returnsCorrectMap(Date from, ZoneId zoneId) {
        // GIVEN
        when(optionsMock.getZoneId()).thenReturn(zoneId);
        // WHEN
        Map<String, Object> result = DateConversions.toMap(from, converterMock);
        // THEN
        assertNotNull(result, "Resulting map must not be null");
        assertEquals(4, result.size(), "Map must contain exactly four entries");
        ZonedDateTime expectedZdt = ZonedDateTime.ofInstant(from.toInstant(), zoneId);
        assertEquals(expectedZdt.toLocalDate().toString(), result.get(MapConversions.DATE), "DATE entry does not match expected local date");
        assertEquals(expectedZdt.toLocalTime().toString(), result.get(MapConversions.TIME), "TIME entry does not match expected local time");
        assertEquals(zoneId.toString(), result.get(MapConversions.ZONE), "ZONE entry does not match the configured zone");
        assertEquals(from.getTime(), result.get(MapConversions.EPOCH_MILLIS), "EPOCH_MILLIS entry does not match the original epoch millis");
    }

    @Test
    void toMap_nullFrom_throwsNullPointerException() {
        // GIVEN
        // No stubbing needed – the method should fail before accessing options.
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> DateConversions.toMap(null, converterMock), "Passing a null `from` argument must throw NPE");
    }

    @Test
    void toMap_invalidType_throwsClassCastException() {
        // GIVEN
        Object notADate = "not a date";
        // WHEN / THEN
        assertThrows(ClassCastException.class, () -> DateConversions.toMap(notADate, converterMock), "Passing a non‑Date object must trigger a ClassCastException");
    }

    @Test
    void toMap_nullConverter_throwsNullPointerException() {
        // GIVEN
        Date date = new Date(0L);
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> DateConversions.toMap(date, null), "Passing a null `converter` must throw NPE");
    }
}
