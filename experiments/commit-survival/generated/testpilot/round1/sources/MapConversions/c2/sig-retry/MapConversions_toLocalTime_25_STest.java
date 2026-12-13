package com.cedarsoftware.util.convert;

import org.junit.Test;
import static org.junit.Assert.*;

import java.time.LocalTime;
import java.sql.Time;
import java.util.HashMap;
import java.util.Map;

/**
 * Tests for {@link MapConversions#toLocalTime(Object, Converter)}.
 *
 * The {@code toLocalTime} method expects a {@link Map} representation of a time
 * (with keys {@code hour}, {@code minute}, {@code second} and optionally
 * {@code nano}) or a value that can be directly converted (e.g. {@link Time} or
 * {@link LocalTime}).  The original test passed a plain {@code String} which
 * caused a {@code ClassCastException} because the implementation casts the
 * first argument to {@code Map}.  This fixed version supplies a proper map
 * representation and retains the other useful test cases.
 */
public class MapConversions_toLocalTime_25_STest {

    @Test
    public void testToLocalTime_fromMap() {
        // 1. Convert a well‑formed map representation of a time.
        Map<String, Object> timeMap = new HashMap<>();
        timeMap.put("hour", 12);
        timeMap.put("minute", 34);
        timeMap.put("second", 56);
        // 'nano' is optional; omitted here.
        Object resultMap = MapConversions.toLocalTime(timeMap, null);
        assertEquals(LocalTime.of(12, 34, 56), resultMap);
    }

    @Test
    public void testToLocalTime_fromSqlTime() {
        // 2. Convert a java.sql.Time instance.
        Time sqlTime = Time.valueOf("01:02:03");
        Object resultSqlTime = MapConversions.toLocalTime(sqlTime, null);
        assertEquals(LocalTime.of(1, 2, 3), resultSqlTime);
    }

    @Test
    public void testToLocalTime_alreadyLocalTime() {
        // 3. Pass an already‑converted LocalTime – should be returned unchanged.
        LocalTime already = LocalTime.of(9, 8, 7);
        Object resultAlready = MapConversions.toLocalTime(already, null);
        assertSame(already, resultAlready);
    }

    @Test
    public void testToLocalTime_nullInput() {
        // 4. Null input should yield null (no exception).
        assertNull(MapConversions.toLocalTime(null, null));
    }
}
