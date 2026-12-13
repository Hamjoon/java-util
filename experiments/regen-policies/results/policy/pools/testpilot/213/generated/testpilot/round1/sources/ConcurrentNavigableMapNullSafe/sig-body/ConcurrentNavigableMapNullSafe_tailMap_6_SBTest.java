package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableMapNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.concurrent.ConcurrentNavigableMap;
import java.util.concurrent.ConcurrentSkipListMap;
import java.util.Map;

public class ConcurrentNavigableMapNullSafe_tailMap_6_SBTest {

    @Test
    public void testTailMap() {
        // Set up an underlying ConcurrentNavigableMap with a null key and several normal keys
        ConcurrentNavigableMap<String, String> internal = new ConcurrentSkipListMap<>();
        internal.put(null, "nullVal");
        internal.put("a", "A");
        internal.put("b", "B");
        internal.put("c", "C");

        // Wrap it with the null‑safe view
        ConcurrentNavigableMapNullSafe<String, String> safe = new ConcurrentNavigableMapNullSafe<>(internal, null);

        // 1. inclusive = true, fromKey = "b"
        ConcurrentNavigableMap<String, String> tailInc = safe.tailMap("b", true);
        assertEquals("Inclusive tailMap from \"b\" should contain 2 entries", 2, tailInc.size());
        assertTrue("Should contain key \"b\"", tailInc.containsKey("b"));
        assertTrue("Should contain key \"c\"", tailInc.containsKey("c"));
        assertFalse("Should not contain key \"a\"", tailInc.containsKey("a"));
        assertFalse("Should not contain null key", tailInc.containsKey(null));

        // 2. inclusive = false, fromKey = "b"
        ConcurrentNavigableMap<String, String> tailExc = safe.tailMap("b", false);
        assertEquals("Exclusive tailMap from \"b\" should contain 1 entry", 1, tailExc.size());
        assertFalse("Should not contain key \"b\"", tailExc.containsKey("b"));
        assertTrue("Should contain key \"c\"", tailExc.containsKey("c"));
        assertFalse("Should not contain key \"a\"", tailExc.containsKey("a"));
        assertFalse("Should not contain null key", tailExc.containsKey(null));

        // 3. inclusive = true, fromKey = null
        ConcurrentNavigableMap<String, String> tailNullInc = safe.tailMap(null, true);
        assertEquals("Inclusive tailMap from null should contain all 4 entries", 4, tailNullInc.size());
        assertTrue("Should contain null key", tailNullInc.containsKey(null));
        assertTrue("Should contain key \"a\"", tailNullInc.containsKey("a"));
        assertTrue("Should contain key \"b\"", tailNullInc.containsKey("b"));
        assertTrue("Should contain key \"c\"", tailNullInc.containsKey("c"));

        // 4. inclusive = false, fromKey = null
        ConcurrentNavigableMap<String, String> tailNullExc = safe.tailMap(null, false);
        assertEquals("Exclusive tailMap from null should contain 3 entries (no null key)", 3, tailNullExc.size());
        assertFalse("Should not contain null key", tailNullExc.containsKey(null));
        assertTrue("Should contain key \"a\"", tailNullExc.containsKey("a"));
        assertTrue("Should contain key \"b\"", tailNullExc.containsKey("b"));
        assertTrue("Should contain key \"c\"", tailNullExc.containsKey("c"));

        // 5. Verify that modifications on the returned view affect the original map
        tailInc.remove("c");
        assertFalse("Original map should no longer contain \"c\" after removal via tailMap", safe.containsKey("c"));
        assertFalse("Internal map should no longer contain \"c\" after removal via tailMap", internal.containsKey("c"));
        // Ensure other keys remain untouched
        assertTrue("Original map should still contain \"b\"", safe.containsKey("b"));
        assertTrue("Original map should still contain null key", safe.containsKey(null));
    }
}
