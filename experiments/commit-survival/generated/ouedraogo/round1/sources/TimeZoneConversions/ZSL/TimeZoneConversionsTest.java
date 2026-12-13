package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactLinkedMap;
import java.time.ZoneId;
import java.util.Map;
import java.util.TimeZone;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class TimeZoneConversionsTest {

    // Helper to create a dummy Converter – the implementation under test does not use it.
    private static Converter dummyConverter() {
        return new Converter(new ConverterOptions());
    }

    @Test
    public void toStringReturnsTimeZoneId_ForStandardZones() {
        Converter conv = dummyConverter();

        TimeZone utc = TimeZone.getTimeZone("UTC");
        assertEquals("UTC", TimeZoneConversions.toString(utc, conv));

        TimeZone ny = TimeZone.getTimeZone("America/New_York");
        assertEquals("America/New_York", TimeZoneConversions.toString(ny, conv));

        TimeZone tokyo = TimeZone.getTimeZone("Asia/Tokyo");
        assertEquals("Asia/Tokyo", TimeZoneConversions.toString(tokyo, conv));
    }

    @Test(expected = NullPointerException.class)
    public void toStringThrowsNPE_WhenTimeZoneIsNull() {
        Converter conv = dummyConverter();
        TimeZoneConversions.toString(null, conv);
    }

    @Test(expected = ClassCastException.class)
    public void toStringThrowsClassCastException_WhenObjectIsNotTimeZone() {
        Converter conv = dummyConverter();
        TimeZoneConversions.toString("not a timezone", conv);
    }

    @Test
    public void toZoneIdReturnsEquivalentZoneId() {
        Converter conv = dummyConverter();

        TimeZone tz = TimeZone.getTimeZone("Europe/Paris");
        ZoneId expected = ZoneId.of(tz.getID());
        ZoneId actual = TimeZoneConversions.toZoneId(tz, conv);

        assertEquals(expected, actual);
    }

    @Test(expected = NullPointerException.class)
    public void toZoneIdThrowsNPE_WhenTimeZoneIsNull() {
        Converter conv = dummyConverter();
        TimeZoneConversions.toZoneId(null, conv);
    }

    @Test(expected = ClassCastException.class)
    public void toZoneIdThrowsClassCastException_WhenObjectIsNotTimeZone() {
        Converter conv = dummyConverter();
        TimeZoneConversions.toZoneId(12345, conv);
    }

    @Test
    public void toMapContainsOnlyZoneKeyWithCorrectId() {
        Converter conv = dummyConverter();

        TimeZone tz = TimeZone.getTimeZone("Australia/Sydney");
        Map<String, Object> result = TimeZoneConversions.toMap(tz, conv);

        // The map should be an instance of CompactLinkedMap (implementation detail, but useful to assert)
        assertThat(result, instanceOf(CompactLinkedMap.class));

        // It must contain exactly one entry with key MapConversions.ZONE
        assertEquals(1, result.size());
        assertTrue("Map should contain the ZONE key", result.containsKey(MapConversions.ZONE));
        assertEquals(tz.getID(), result.get(MapConversions.ZONE));
    }

    @Test(expected = NullPointerException.class)
    public void toMapThrowsNPE_WhenTimeZoneIsNull() {
        Converter conv = dummyConverter();
        TimeZoneConversions.toMap(null, conv);
    }

    @Test(expected = ClassCastException.class)
    public void toMapThrowsClassCastException_WhenObjectIsNotTimeZone() {
        Converter conv = dummyConverter();
        TimeZoneConversions.toMap(new Object(), conv);
    }
}
