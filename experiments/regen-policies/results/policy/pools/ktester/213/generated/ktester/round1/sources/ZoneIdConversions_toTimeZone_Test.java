package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.time.ZoneId;
import java.util.TimeZone;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.time.ZoneOffset;
import java.util.stream.Stream;
import static org.junit.jupiter.params.provider.Arguments.arguments;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ZoneIdConversions_toTimeZone_Test {

    private Converter converter;

    @BeforeEach
    void setupBeforeEach() {
        // The real Converter is not used by the method under test, but we initialise a mock
        // to keep the test environment realistic.
        converter = mock(Converter.class);
    }

    private static Stream<Arguments> validZoneIdProvider() {
        return Stream.of(// Standard region based ZoneId
        arguments(ZoneId.of("America/New_York"), "America/New_York"), // ZoneOffset representing UTC (ZoneOffset implements ZoneId)
        arguments(ZoneOffset.UTC, "Z"), // Positive hour offset
        arguments(ZoneOffset.ofHours(5), "+05:00"));
    }

    @Test
    void toTimeZone_WithUtcZoneId_ReturnsUtcTimeZone() {
        // given
        ZoneId zoneId = ZoneId.of("UTC");
        // when
        TimeZone tz = ZoneIdConversions.toTimeZone(zoneId, converter);
        // then
        assertNotNull(tz, "The returned TimeZone should not be null");
        assertEquals("UTC", tz.getID(), "TimeZone ID should match the input ZoneId");
    }

    @Test
    void toTimeZone_WithNewYorkZoneId_ReturnsCorrectTimeZone() {
        // given
        ZoneId zoneId = ZoneId.of("America/New_York");
        // when
        TimeZone tz = ZoneIdConversions.toTimeZone(zoneId, converter);
        // then
        assertNotNull(tz, "The returned TimeZone should not be null");
        // TimeZone.getTimeZone normalises the ID; for known IDs it returns the same string.
        assertEquals("America/New_York", tz.getID(), "TimeZone ID should correspond to the New York ZoneId");
    }

    @Test
    void toTimeZone_WithInvalidObject_ThrowsClassCastException() {
        // given
        Object notAZoneId = "not-a-zone-id";
        // when / then
        assertThrows(ClassCastException.class, () -> ZoneIdConversions.toTimeZone(notAZoneId, converter), "A non‑ZoneId object should cause a ClassCastException");
    }

    /* -------------------------------------------------------------
     *  Group: Valid ZoneId conversion
     * ------------------------------------------------------------- */
    @ParameterizedTest(name = "{index} => from={0}, expectedId={1}")
    @MethodSource("validZoneIdProvider")
    void toTimeZone_ValidZoneId_ReturnsExpectedTimeZone(Object from, String expectedId) {
        // The method ignores the converter, so we can safely pass null here.
        TimeZone tz = ZoneIdConversions.toTimeZone(from, null);
        assertNotNull(tz, "Returned TimeZone must not be null");
        assertEquals(expectedId, tz.getID(), () -> "TimeZone ID should be \"" + expectedId + "\" for input " + from);
    }

    /* -------------------------------------------------------------
     *  Group: Null ZoneId handling
     * ------------------------------------------------------------- */
    @Test
    void toTimeZone_NullZoneId_ThrowsNullPointerException() {
        // Passing null as the ZoneId should trigger a NPE from TimeZone.getTimeZone(ZoneId)
        assertThrows(NullPointerException.class, () -> ZoneIdConversions.toTimeZone(null, null), "A null ZoneId must cause NullPointerException");
    }

    /* -------------------------------------------------------------
     *  Group: Invalid type handling
     * ------------------------------------------------------------- */
    @Test
    void toTimeZone_InvalidObject_ThrowsClassCastException() {
        Object notAZoneId = "not-a-zone-id";
        assertThrows(ClassCastException.class, () -> ZoneIdConversions.toTimeZone(notAZoneId, null), "Providing a non‑ZoneId object should result in ClassCastException");
    }

    /* -------------------------------------------------------------
     *  Group: Region ZoneId conversion
     * ------------------------------------------------------------- */
    @Test
    void toTimeZone_RegionZoneId_ReturnsMatchingTimeZone() {
        ZoneId zoneId = ZoneId.of("Europe/Paris");
        TimeZone tz = ZoneIdConversions.toTimeZone(zoneId, null);
        assertNotNull(tz);
        assertEquals("Europe/Paris", tz.getID(), "Region based ZoneId should preserve its identifier");
    }

    /* -------------------------------------------------------------
     *  Group: GMT offset ZoneId conversion
     * ------------------------------------------------------------- */
    @Test
    void toTimeZone_GmtOffsetZoneId_ReturnsExactOffsetId() {
        ZoneId zoneId = ZoneId.of("GMT+02:00");
        TimeZone tz = ZoneIdConversions.toTimeZone(zoneId, null);
        assertNotNull(tz);
        assertEquals("GMT+02:00", tz.getID(), "GMT offset style ZoneId must retain the exact offset string");
    }

    /* -------------------------------------------------------------
     *  Group: Negative ZoneOffset conversion
     * ------------------------------------------------------------- */
    @Test
    void toTimeZone_NegativeZoneOffset_ReturnsSignedOffsetId() {
        ZoneOffset offset = ZoneOffset.ofHoursMinutes(-5, -30);
        TimeZone tz = ZoneIdConversions.toTimeZone(offset, null);
        assertNotNull(tz);
        assertEquals("-05:30", tz.getID(), "Negative hour‑minute offset must be reflected in the TimeZone ID");
    }

    /* -------------------------------------------------------------
     *  Group: Explicit UTC ZoneId conversion
     * ------------------------------------------------------------- */
    @Test
    void toTimeZone_UtcZoneId_ReturnsUtcTimeZone() {
        ZoneId utc = ZoneId.of("UTC");
        TimeZone tz = ZoneIdConversions.toTimeZone(utc, null);
        assertNotNull(tz);
        assertEquals("UTC", tz.getID(), "Literal \"UTC\" ZoneId should result in a TimeZone with ID \"UTC\"");
    }

    /* -------------------------------------------------------------
     *  Group: Non‑null converter ignored
     * ------------------------------------------------------------- */
    @Test
    void toTimeZone_NonNullConverter_IgnoredAndReturnsCorrectTimeZone(@Mock Converter dummyConverter) {
        ZoneId zoneId = ZoneId.of("America/Los_Angeles");
        // The dummyConverter is a Mockito mock; the method under test should ignore it.
        TimeZone tz = ZoneIdConversions.toTimeZone(zoneId, dummyConverter);
        assertNotNull(tz);
        assertEquals("America/Los_Angeles", tz.getID(), "Method must ignore the provided Converter and still return correct TimeZone");
    }
}
