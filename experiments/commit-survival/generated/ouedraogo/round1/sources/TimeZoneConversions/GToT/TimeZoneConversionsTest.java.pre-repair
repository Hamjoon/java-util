package com.cedarsoftware.util.convert;

import java.time.ZoneId;
import java.util.Map;
import java.util.TimeZone;

import com.cedarsoftware.util.CompactLinkedMap;
import org.junit.Test;

import static org.junit.Assert.*;

public class TimeZoneConversionsTest {

    /* --------------------------------------------------------------------- *
     * Helper to create a minimal Converter required by the API under test. *
     * --------------------------------------------------------------------- */
    private static Converter dummyConverter() {
        return new Converter(new ConverterOptions());
    }

    /* --------------------------------------------------------------------- *
     * 1️⃣  Basic (happy‑path) tests                                           *
     * --------------------------------------------------------------------- */

    @Test
    public void basic_toString_returnsId() {
        TimeZone tz = TimeZone.getTimeZone("UTC");
        String result = TimeZoneConversions.toString(tz, dummyConverter());
        assertEquals("UTC", result);
    }

    @Test
    public void basic_toZoneId_returnsMatchingZoneId() {
        TimeZone tz = TimeZone.getTimeZone("America/New_York");
        ZoneId zoneId = TimeZoneConversions.toZoneId(tz, dummyConverter());
        assertEquals(ZoneId.of("America/New_York"), zoneId);
    }

    @Test
    public void basic_toMap_containsZoneEntry() {
        TimeZone tz = TimeZone.getTimeZone("GMT+02:00");
        Map<String, Object> map = TimeZoneConversions.toMap(tz, dummyConverter());

        assertTrue(map instanceof CompactLinkedMap);
        assertEquals(1, map.size());
        assertEquals(tz.getID(), map.get(MapConversions.ZONE));
    }

    /* --------------------------------------------------------------------- *
     * 2️⃣  Edge‑case / exception tests                                      *
     * --------------------------------------------------------------------- */

    // ----- toString edge cases -----
    @Test(expected = NullPointerException.class)
    public void toString_nullFrom_throwsNPE() {
        TimeZoneConversions.toString(null, dummyConverter());
    }

    @Test(expected = ClassCastException.class)
    public void toString_wrongType_throwsCCE() {
        TimeZoneConversions.toString("not a timezone", dummyConverter());
    }

    @Test
    public void toString_emptyId_returnsEmptyString() {
        // TimeZone.getTimeZone("") returns a GMT zone whose ID is "GMT"
        TimeZone tz = TimeZone.getTimeZone("");
        String result = TimeZoneConversions.toString(tz, dummyConverter());
        assertEquals("GMT", result);
    }

    // ----- toZoneId edge cases -----
    @Test(expected = NullPointerException.class)
    public void toZoneId_nullFrom_throwsNPE() {
        TimeZoneConversions.toZoneId(null, dummyConverter());
    }

    @Test(expected = ClassCastException.class)
    public void toZoneId_wrongType_throwsCCE() {
        TimeZoneConversions.toZoneId(123, dummyConverter());
    }

    @Test(expected = java.time.DateTimeException.class)
    public void toZoneId_malformedId_throwsDateTimeException() {
        // Create a TimeZone with an illegal ID (anonymous subclass)
        TimeZone malformed = new TimeZone() {
            @Override public String getID() { return "BAD_ID@@"; }
            @Override public int getRawOffset() { return 0; }
            @Override public void setRawOffset(int offset) {}
            @Override public boolean useDaylightTime() { return false; }
            @Override public boolean inDaylightTime(java.util.Date date) { return false; }
        };
        TimeZoneConversions.toZoneId(malformed, dummyConverter());
    }

    // ----- toMap edge cases -----
    @Test(expected = NullPointerException.class)
    public void toMap_nullFrom_throwsNPE() {
        TimeZoneConversions.toMap(null, dummyConverter());
    }

    @Test(expected = ClassCastException.class)
    public void toMap_wrongType_throwsCCE() {
        TimeZoneConversions.toMap(new Object(), dummyConverter());
    }

    @Test
    public void toMap_emptyId_stillContainsKey() {
        TimeZone tz = TimeZone.getTimeZone("");
        Map<String, Object> map = TimeZoneConversions.toMap(tz, dummyConverter());
        assertEquals(tz.getID(), map.get(MapConversions.ZONE));
    }
}
