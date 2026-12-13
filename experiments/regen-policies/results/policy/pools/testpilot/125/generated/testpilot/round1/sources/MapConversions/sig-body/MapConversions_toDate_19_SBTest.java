package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactMap;
import java.util.Date;
import java.util.Map;
import org.junit.Test;
import static org.junit.Assert.*;

public class MapConversions_toDate_19_SBTest {

    @Test
    public void testToDate() {
        // Simple Converter implementation that returns the source object when the target type matches,
        // otherwise returns null. This is sufficient for the internal calls made by MapConversions.
        Converter converter = new Converter() {
            @Override
            @SuppressWarnings("unchecked")
            public <T> T convert(Object from, Class<T> to) {
                if (to.isInstance(from)) {
                    return (T) from;
                }
                return null;
            }
        };

        // -----------------------------------------------------------------
        // 1) Branch where toEpochMillis returns a non‑null entry.
        //    Supplying a plain Long should be interpreted as epoch milliseconds.
        // -----------------------------------------------------------------
        Long epochMillis = 123_456_789L;                     // 123,456,789 ms since epoch
        Date dateFromEpoch = MapConversions.toDate(epochMillis, converter);
        assertNotNull("Date should not be null when epoch millis are supplied", dateFromEpoch);
        assertEquals("Date time should match the supplied epoch milliseconds",
                     epochMillis.longValue(), dateFromEpoch.getTime());

        // -----------------------------------------------------------------
        // 2) Branch where toEpochMillis returns null.
        //    Provide a map that does NOT contain epoch fields but does contain a
        //    "date" entry. The MapConversions logic should fall back to fromMap()
        //    and return the Date instance stored under the "date" key.
        // -----------------------------------------------------------------
        Date expectedDate = new Date(987_654_321L);
        Map<String, Object> map = new CompactMap<>();
        map.put("date", expectedDate);   // key recognised by fromMap() as a Date source

        Date dateFromMap = MapConversions.toDate(map, converter);
        assertNotNull("Date should not be null when a map with a 'date' entry is supplied", dateFromMap);
        // The returned Date should be the exact same instance that was stored in the map.
        assertSame("MapConversions should return the Date instance from the map", expectedDate, dateFromMap);
    }
}
