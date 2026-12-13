package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableNavigableMap;
import org.junit.Test;
import java.util.Map;
import static org.junit.Assert.*;

public class SealableNavigableMap_lastEntry_24_SBTest {

    @Test
    public void testLastEntry() {
        // Explicit generic type arguments are required for compatibility with older Java versions
        SealableNavigableMap<Integer, String> map = new SealableNavigableMap<Integer, String>();
        map.put(10, "ten");
        map.put(5,  "five");
        map.put(20, "twenty");
        map.put(15, "fifteen");

        // Verify that lastEntry returns the entry with the highest key (20)
        Map.Entry<Integer, String> last = map.lastEntry();
        assertNotNull("lastEntry() should not return null for a non‑empty map", last);
        assertEquals("The key of the last entry should be the greatest key in the map",
                     Integer.valueOf(20), last.getKey());
        assertEquals("The value of the last entry should match the inserted value",
                     "twenty", last.getValue());

        // Ensure that the map remains navigable after calling lastEntry()
        // (e.g., we can still retrieve the first entry correctly)
        Map.Entry<Integer, String> first = map.firstEntry();
        assertNotNull(first);
        assertEquals(Integer.valueOf(5), first.getKey());
        assertEquals("five", first.getValue());
    }
}
