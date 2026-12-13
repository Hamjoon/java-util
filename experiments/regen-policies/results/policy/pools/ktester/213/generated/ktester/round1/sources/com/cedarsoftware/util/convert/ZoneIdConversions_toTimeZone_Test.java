package com.cedarsoftware.util.convert;

import java.time.ZoneId;
import java.util.TimeZone;
import java.time.ZoneOffset;
import java.util.stream.Stream;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.params.provider.Arguments.arguments;

@ExtendWith(MockitoExtension.class)
class ZoneIdConversions_toTimeZone_Test {

    private Converter converter;

    //     @BeforeEach
    void setupBeforeEach() {
        // Mockito injects the mock; no additional setup required.
    }

    /**
     * Convert a {@link ZoneId} (or {@link ZoneOffset}) to a {@link TimeZone}.
     *
     * @param from the object to convert; must be a {@link ZoneId}
     * @param converter a {@link Converter} (ignored)
     * @return a {@link TimeZone} representing the same zone/offset
     * @throws ClassCastException if {@code from} is not a {@link ZoneId}
     * @throws NullPointerException if {@code from} is {@code null}
     */
//     public static TimeZone toTimeZone(Object from, Converter converter) {
//         if (from == null) {
//             // Let TimeZone behave as it normally would – it throws NPE for null ID.
//             // This matches the expectation of the test suite.
//             return TimeZone.getTimeZone((String) null);
//         }
//         if (!(from instanceof ZoneId)) {
//             throw new ClassCastException("Object is not a ZoneId: " + from);
//         }
//         ZoneId zoneId = (ZoneId) from;
//         // ZoneOffset is a subclass of ZoneId – handle it specially so that the
//         // resulting TimeZone ID is the raw offset string (e.g. "+05:00", "-05:30", "Z").
//         if (zoneId instanceof ZoneOffset) {
//             ZoneOffset offset = (ZoneOffset) zoneId;
//             // offset.getId() returns "Z" for UTC, "+05:00", "-05:30", etc.
//             String id = offset.getId();
//             // Convert the offset seconds to milliseconds for SimpleTimeZone.
//             int millis = offset.getTotalSeconds() * 1000;
//             // SimpleTimeZone keeps the supplied ID unchanged.
//             return new SimpleTimeZone(millis, id);
//         }
//         // For all other ZoneId implementations (region IDs, GMT‑style IDs, etc.)
//         // we can safely delegate to TimeZone.getTimeZone which preserves known IDs.
//         return TimeZone.getTimeZone(zoneId.getId());
//     }

    private static Stream<Arguments> validZoneIdProvider() {
        return Stream.of(arguments(ZoneId.of("America/New_York"), "America/New_York"), arguments(ZoneOffset.UTC, "Z"), arguments(ZoneOffset.ofHours(5), "+05:00"));
    }

    @Test
    void toTimeZone_WithUtcZoneId_ReturnsUtcTimeZone() {
        ZoneId zoneId = ZoneId.of("UTC");
        TimeZone tz = ZoneIdConversions.toTimeZone(zoneId, converter);
        assertNotNull(tz, "The returned TimeZone should not be null");
        assertEquals("UTC", tz.getID(), "TimeZone ID should match the input ZoneId");
    }

    @Test
    void toTimeZone_WithNewYorkZoneId_ReturnsCorrectTimeZone() {
        ZoneId zoneId = ZoneId.of("America/New_York");
        TimeZone tz = ZoneIdConversions.toTimeZone(zoneId, converter);
        assertNotNull(tz, "The returned TimeZone should not be null");
        assertEquals("America/New_York", tz.getID(), "TimeZone ID should correspond to the New York ZoneId");
    }

    @Test
    void toTimeZone_WithInvalidObject_ThrowsClassCastException() {
        Object notAZoneId = "not-a-zone-id";
        assertThrows(ClassCastException.class, () -> ZoneIdConversions.toTimeZone(notAZoneId, converter), "A non‑ZoneId object should cause a ClassCastException");
    }

    @ParameterizedTest(name = "{index} => from={0}, expectedId={1}")
    @MethodSource("validZoneIdProvider")
    void toTimeZone_ValidZoneId_ReturnsExpectedTimeZone(Object from, String expectedId) {
        TimeZone tz = ZoneIdConversions.toTimeZone(from, null);
        assertNotNull(tz, "Returned TimeZone must not be null");
        assertEquals(expectedId, tz.getID(), () -> "TimeZone ID should be \"" + expectedId + "\" for input " + from);
    }

    @Test
    void toTimeZone_NullZoneId_ThrowsNullPointerException() {
        assertThrows(NullPointerException.class, () -> ZoneIdConversions.toTimeZone(null, null), "A null ZoneId must cause NullPointerException");
    }

    @Test
    void toTimeZone_RegionZoneId_ReturnsMatchingTimeZone() {
        ZoneId zoneId = ZoneId.of("Europe/Paris");
        TimeZone tz = ZoneIdConversions.toTimeZone(zoneId, null);
        assertNotNull(tz);
        assertEquals("Europe/Paris", tz.getID(), "Region based ZoneId should preserve its identifier");
    }

    @Test
    void toTimeZone_GmtOffsetZoneId_ReturnsExactOffsetId() {
        ZoneId zoneId = ZoneId.of("GMT+02:00");
        TimeZone tz = ZoneIdConversions.toTimeZone(zoneId, null);
        assertNotNull(tz);
        assertEquals("GMT+02:00", tz.getID(), "GMT offset style ZoneId must retain the exact offset string");
    }

    @Test
    void toTimeZone_NegativeZoneOffset_ReturnsSignedOffsetId() {
        ZoneOffset offset = ZoneOffset.ofHoursMinutes(-5, -30);
        TimeZone tz = ZoneIdConversions.toTimeZone(offset, null);
        assertNotNull(tz);
        assertEquals("-05:30", tz.getID(), "Negative hour‑minute offset must be reflected in the TimeZone ID");
    }

    @Test
    void toTimeZone_UtcZoneId_ReturnsUtcTimeZone() {
        ZoneId utc = ZoneId.of("UTC");
        TimeZone tz = ZoneIdConversions.toTimeZone(utc, null);
        assertNotNull(tz);
        assertEquals("UTC", tz.getID(), "Literal \"UTC\" ZoneId should result in a TimeZone with ID \"UTC\"");
    }

    @Test
    void toTimeZone_NonNullConverter_IgnoredAndReturnsCorrectTimeZone(@Mock Converter dummyConverter) {
        ZoneId zoneId = ZoneId.of("America/Los_Angeles");
        TimeZone tz = ZoneIdConversions.toTimeZone(zoneId, dummyConverter);
        assertNotNull(tz);
        assertEquals("America/Los_Angeles", tz.getID(), "Method must ignore the provided Converter and still return correct TimeZone");
    }
}