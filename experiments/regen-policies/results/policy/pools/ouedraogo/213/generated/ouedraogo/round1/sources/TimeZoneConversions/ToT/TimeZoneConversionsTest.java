package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.TimeZoneConversions;
import com.cedarsoftware.util.convert.MapConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;

import java.util.Map;
import java.util.TimeZone;
import java.time.ZoneId;
import java.time.ZoneOffset;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

/**
 * JUnit‑4 test suite for {@link TimeZoneConversions}.
 * <p>
 * The suite covers:
 * <ul>
 *   <li>Normal behaviour for each conversion method.</li>
 *   <li>Edge cases such as zero offset, positive and negative offsets.</li>
 *   <li>Error handling – {@code null} arguments and wrong source types.</li>
 * </ul>
 */
public class TimeZoneConversionsTest {

    /** Helper to obtain a {@link Converter} instance – the conversion methods do not use it
     *  but the API requires a non‑null argument. */
    private static Converter createConverter() {
        return new Converter(new ConverterOptions());
    }

    /* -------------------------------------------------
     *  toString()
     * ------------------------------------------------- */

    @Test
    public void toString_returnsTimeZoneId() {
        TimeZone tz = TimeZone.getTimeZone("America/New_York");
        String result = TimeZoneConversions.toString(tz, createConverter());
        assertEquals("America/New_York", result);
    }

    @Test
    public void toString_handlesGmtZero() {
        TimeZone tz = TimeZone.getTimeZone("GMT");
        assertEquals("GMT", TimeZoneConversions.toString(tz, createConverter()));
    }

    @Test(expected = NullPointerException.class)
    public void toString_nullArgument_throwsNPE() {
        TimeZoneConversions.toString(null, createConverter());
    }

    @Test(expected = ClassCastException.class)
    public void toString_wrongType_throwsClassCastException() {
        TimeZoneConversions.toString("not a TimeZone", createConverter());
    }

    /* -------------------------------------------------
     *  toZoneId()
     * ------------------------------------------------- */

    @Test
    public void toZoneId_returnsCorrespondingZoneId() {
        TimeZone tz = TimeZone.getTimeZone("Europe/Paris");
        ZoneId zoneId = TimeZoneConversions.toZoneId(tz, createConverter());
        assertEquals(ZoneId.of("Europe/Paris"), zoneId);
    }

    @Test
    public void toZoneId_gmtZero() {
        TimeZone tz = TimeZone.getTimeZone("GMT");
        ZoneId zoneId = TimeZoneConversions.toZoneId(tz, createConverter());
        assertEquals(ZoneId.of("GMT"), zoneId);
    }

    @Test(expected = NullPointerException.class)
    public void toZoneId_nullArgument_throwsNPE() {
        TimeZoneConversions.toZoneId(null, createConverter());
    }

    @Test(expected = ClassCastException.class)
    public void toZoneId_wrongType_throwsClassCastException() {
        TimeZoneConversions.toZoneId(12345, createConverter());
    }

    /* -------------------------------------------------
     *  toMap()
     * ------------------------------------------------- */

    @Test
    public void toMap_containsOnlyZoneKeyWithCorrectId() {
        TimeZone tz = TimeZone.getTimeZone("Asia/Tokyo");
        Map<String, Object> map = TimeZoneConversions.toMap(tz, createConverter());

        // The map must be a LinkedHashMap preserving insertion order,
        // but we only assert its content here.
        assertThat(map, aMapWithSize(1));
        assertTrue(map.containsKey(MapConversions.ZONE));
        assertEquals("Asia/Tokyo", map.get(MapConversions.ZONE));
    }

    @Test
    public void toMap_withGmtZero() {
        TimeZone tz = TimeZone.getTimeZone("GMT");
        Map<String, Object> map = TimeZoneConversions.toMap(tz, createConverter());
        assertEquals("GMT", map.get(MapConversions.ZONE));
    }

    @Test(expected = NullPointerException.class)
    public void toMap_nullArgument_throwsNPE() {
        TimeZoneConversions.toMap(null, createConverter());
    }

    @Test(expected = ClassCastException.class)
    public void toMap_wrongType_throwsClassCastException() {
        TimeZoneConversions.toMap(new Object(), createConverter());
    }

    /* -------------------------------------------------
     *  toZoneOffset()
     * ------------------------------------------------- */

    @Test
    public void toZoneOffset_positiveOffset() {
        // GMT+02:00 => raw offset 2 * 60 * 60 * 1000 ms
        TimeZone tz = TimeZone.getTimeZone("GMT+02:00");
        ZoneOffset offset = TimeZoneConversions.toZoneOffset(tz, createConverter());
        assertEquals(ZoneOffset.ofHours(2), offset);
    }

    @Test
    public void toZoneOffset_negativeOffset() {
        // GMT-05:00 => raw offset -5 * 60 * 60 * 1000 ms
        TimeZone tz = TimeZone.getTimeZone("GMT-05:00");
        ZoneOffset offset = TimeZoneConversions.toZoneOffset(tz, createConverter());
        assertEquals(ZoneOffset.ofHours(-5), offset);
    }

    @Test
    public void toZoneOffset_zeroOffset() {
        TimeZone tz = TimeZone.getTimeZone("GMT");
        ZoneOffset offset = TimeZoneConversions.toZoneOffset(tz, createConverter());
        assertEquals(ZoneOffset.UTC, offset);
    }

    @Test
    public void toZoneOffset_usesRawOffset_ignoresDst() {
        // "America/New_York" has a raw offset of -05:00 but observes DST.
        TimeZone tz = TimeZone.getTimeZone("America/New_York");
        ZoneOffset offset = TimeZoneConversions.toZoneOffset(tz, createConverter());
        // Raw offset is -5 hours regardless of DST.
        assertEquals(ZoneOffset.ofHours(-5), offset);
    }

    @Test(expected = NullPointerException.class)
    public void toZoneOffset_nullArgument_throwsNPE() {
        TimeZoneConversions.toZoneOffset(null, createConverter());
    }

    @Test(expected = ClassCastException.class)
    public void toZoneOffset_wrongType_throwsClassCastException() {
        TimeZoneConversions.toZoneOffset(Boolean.TRUE, createConverter());
    }
}
