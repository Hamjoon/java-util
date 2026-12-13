package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.MapConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import java.time.LocalTime;
import java.sql.Time;

/**
 * Tests for {@link MapConversions#toLocalTime(Object, Converter)}.
 */
public class MapConversions_toLocalTime_25_STest {

    @Test
    public void testToLocalTime() {
        // 1. Convert a well‑formed time string.
        Object fromString = "12:34:56";
        Object resultString = MapConversions.toLocalTime(fromString, null);
        assertEquals(LocalTime.of(12, 34, 56), resultString);

        // 2. Convert a java.sql.Time instance.
        Time sqlTime = Time.valueOf("01:02:03");
        Object resultSqlTime = MapConversions.toLocalTime(sqlTime, null);
        assertEquals(LocalTime.of(1, 2, 3), resultSqlTime);

        // 3. Pass an already‑converted LocalTime – should be returned unchanged.
        LocalTime already = LocalTime.of(9, 8, 7);
        Object resultAlready = MapConversions.toLocalTime(already, null);
        assertSame(already, resultAlready);

        // 4. Null input should yield null (no exception).
        assertNull(MapConversions.toLocalTime(null, null));
    }
}
