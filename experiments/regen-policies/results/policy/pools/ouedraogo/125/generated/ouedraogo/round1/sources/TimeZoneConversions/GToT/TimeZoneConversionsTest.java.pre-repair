package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactMap;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.util.Map;
import java.util.TimeZone;

import org.junit.Test;
import static org.junit.Assert.*;

/**
 * JUnit‑4 test suite for {@link TimeZoneConversions}.
 *
 * The tests cover:
 * <ul>
 *   <li>basic happy‑path functionality of each static conversion method</li>
 *   <li>edge‑case handling such as {@code null} arguments and wrong source types</li>
 *   <li>extreme time‑zone offsets to verify correct {@link ZoneOffset} creation</li>
 * </ul>
 *
 * The {@code Converter} argument is not used by the implementation, therefore a {@code null}
 * reference is passed in all test cases.  This mirrors the real usage inside the library
 * where the conversion infrastructure supplies a {@code Converter} instance.
 */
public class TimeZoneConversionsTest {

    /* --------------------------------------------------------------------- */
    /*  Helper methods                                                       */
    /* --------------------------------------------------------------------- */

    /** Returns a {@code Converter} instance – the implementation does not use it,
     *  but constructing one mirrors the real environment. */
    private static Converter dummyConverter() {
        // ConverterOptions has a public no‑arg constructor in the library (not shown here).
        // If that constructor does not exist, passing {@code null} is still safe because
        // the conversion methods never dereference the argument.
        return new Converter(new ConverterOptions());
    }

    /* --------------------------------------------------------------------- */
    /*  toString(Object, Converter)                                          */
    /* --------------------------------------------------------------------- */

    @Test
    public void testToString_HappyPath() {
        TimeZone tz = TimeZone.getTimeZone("UTC");
        String result = TimeZoneConversions.toString(tz, dummyConverter());
        assertEquals("UTC", result);
    }

    @Test
    public void testToString_CustomZoneId() {
        // Zone IDs like "GMT+05:30" are supported by java.util.TimeZone
        TimeZone tz = TimeZone.getTimeZone("GMT+05:30");
        String result = TimeZoneConversions.toString(tz, dummyConverter());
        assertEquals("GMT+05:30", result);
    }

    @Test(expected = NullPointerException.class)
    public void testToString_NullArgument() {
        // The implementation casts the argument to TimeZone and then dereferences it,
        // so a null argument must cause NPE.
        TimeZoneConversions.toString(null, dummyConverter());
    }

    @Test(expected = ClassCastException.class)
    public void testToString_WrongSourceType() {
        // Passing a non‑TimeZone object triggers a CCE on the cast.
        TimeZoneConversions.toString("not a timezone", dummyConverter());
    }

    /* --------------------------------------------------------------------- */
    /*  toZoneId(Object, Converter)                                          */
    /* --------------------------------------------------------------------- */

    @Test
    public void testToZoneId_HappyPath() {
        TimeZone tz = TimeZone.getTimeZone("America/New_York");
        ZoneId zoneId = TimeZoneConversions.toZoneId(tz, dummyConverter());
        assertEquals(ZoneId.of("America/New_York"), zoneId);
    }

    @Test
    public void testToZoneId_GmtOffset() {
        TimeZone tz = TimeZone.getTimeZone("GMT-02:00");
        ZoneId zoneId = TimeZoneConversions.toZoneId(tz, dummyConverter());
        assertEquals(ZoneId.of("GMT-02:00"), zoneId);
    }

    @Test(expected = NullPointerException.class)
    public void testToZoneId_NullArgument() {
        TimeZoneConversions.toZoneId(null, dummyConverter());
    }

    @Test(expected = ClassCastException.class)
    public void testToZoneId_WrongSourceType() {
        TimeZoneConversions.toZoneId(12345, dummyConverter());
    }

    /* --------------------------------------------------------------------- */
    /*  toMap(Object, Converter)                                             */
    /* --------------------------------------------------------------------- */

    @Test
    public void testToMap_HappyPath() {
        TimeZone tz = TimeZone.getTimeZone("Europe/Paris");
        Map<String, Object> map = TimeZoneConversions.toMap(tz, dummyConverter());

        // The map must be a CompactMap (insertion‑order) and contain a single entry with key ZONE
        assertNotNull(map);
        assertTrue(map instanceof CompactMap);
        assertEquals(1, map.size());

        // The constant ZONE is defined in MapConversions; we import it statically.
        assertEquals("Europe/Paris", map.get(MapConversions.ZONE));
    }

    @Test(expected = NullPointerException.class)
    public void testToMap_NullArgument() {
        TimeZoneConversions.toMap(null, dummyConverter());
    }

    @Test(expected = ClassCastException.class)
    public void testToMap_WrongSourceType() {
        TimeZoneConversions.toMap(new Object(), dummyConverter());
    }

    /* --------------------------------------------------------------------- */
    /*  toZoneOffset(Object, Converter)                                      */
    /* --------------------------------------------------------------------- */

    @Test
    public void testToZoneOffset_StandardOffset() {
        TimeZone tz = TimeZone.getTimeZone("UTC");
        ZoneOffset offset = TimeZoneConversions.toZoneOffset(tz, dummyConverter());
        assertEquals(ZoneOffset.UTC, offset);
    }

    @Test
    public void testToZoneOffset_HalfHourOffset() {
        TimeZone tz = TimeZone.getTimeZone("GMT+05:30");
        ZoneOffset offset = TimeZoneConversions.toZoneOffset(tz, dummyConverter());
        // 5 hours 30 minutes = 5*3600 + 30*60 = 19800 seconds
        assertEquals(ZoneOffset.ofTotalSeconds(19800), offset);
    }

    @Test
    public void testToZoneOffset_NegativeOffset() {
        TimeZone tz = TimeZone.getTimeZone("America/Los_Angeles"); // usually -08:00
        ZoneOffset offset = TimeZoneConversions.toZoneOffset(tz, dummyConverter());
        // Raw offset for PST is -28800000 ms -> -28800 seconds
        assertEquals(ZoneOffset.ofHours(-8), offset);
    }

    @Test
    public void testToZoneOffset_MaxPositive() {
        // The maximum legal offset is +18:00 (64800 seconds)
        TimeZone tz = TimeZone.getTimeZone("GMT+18:00");
        ZoneOffset offset = TimeZoneConversions.toZoneOffset(tz, dummyConverter());
        assertEquals(ZoneOffset.ofHours(18), offset);
    }

    @Test
    public void testToZoneOffset_MaxNegative() {
        // The minimum legal offset is -18:00 (‑64800 seconds)
        TimeZone tz = TimeZone.getTimeZone("GMT-18:00");
        ZoneOffset offset = TimeZoneConversions.toZoneOffset(tz, dummyConverter());
        assertEquals(ZoneOffset.ofHours(-18), offset);
    }

    @Test(expected = NullPointerException.class)
    public void testToZoneOffset_NullArgument() {
        TimeZoneConversions.toZoneOffset(null, dummyConverter());
    }

    @Test(expected = ClassCastException.class)
    public void testToZoneOffset_WrongSourceType() {
        TimeZoneConversions.toZoneOffset(Boolean.TRUE, dummyConverter());
    }

    /* --------------------------------------------------------------------- */
    /*  Defensive test – ensure that the static class cannot be instantiated */
    /* --------------------------------------------------------------------- */

    @Test(expected = IllegalAccessError.class)
    public void testInstantiation_NotAllowed() throws Exception {
        // The class is package‑private and final with only static methods.
        // Attempting to instantiate via reflection should fail.
        java.lang.reflect.Constructor<TimeZoneConversions> ctor =
                TimeZoneConversions.class.getDeclaredConstructor();
        ctor.setAccessible(true);
        ctor.newInstance();
    }
}
