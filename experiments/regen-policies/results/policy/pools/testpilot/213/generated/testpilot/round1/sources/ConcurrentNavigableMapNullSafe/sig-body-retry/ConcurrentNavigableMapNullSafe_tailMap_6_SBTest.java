package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableMapNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.concurrent.ConcurrentNavigableMap;
import java.util.concurrent.ConcurrentSkipListMap;

/**
 * Fixed test for {@link ConcurrentNavigableMapNullSafe#tailMap(Object, boolean)}.
 *
 * <p>The original test attempted to insert a {@code null} key directly into a
 * {@link ConcurrentSkipListMap}, which is illegal and caused a runtime
 * {@code NullPointerException}.  The {@code ConcurrentNavigableMapNullSafe}
 * wrapper stores the {@code null} key/value internally, so the test now
 * inserts the {@code null} entry via the wrapper itself.  In addition the
 * diamond operator caused a compilation error on Java 7/8 because the
 * generic type arguments could not be inferred; the constructor call now
 * supplies the type arguments explicitly.</p>
 */
public class ConcurrentNavigableMapNullSafe_tailMap_6_SBTest {

    @Test
    public void testTailMap() {
        // 1️⃣  Set up an underlying ConcurrentNavigableMap without a null key
        ConcurrentNavigableMap<String, String> internal = new ConcurrentSkipListMap<>();
        internal.put("a", "A");
        internal.put("b", "B");
        internal.put("c", "C");

        // 2️⃣  Wrap it with the null‑safe view (null is the designated null‑key sentinel)
        ConcurrentNavigableMapNullSafe<String, String> safe =
                new ConcurrentNavigableMapNullSafe<String, String>(internal, null);

        // 3️⃣  Insert the null key/value via the safe wrapper (the wrapper stores it separately)
        safe.put(null, "nullVal");

        // -----------------------------------------------------------------
        // 4️⃣  inclusive = true, fromKey = "b"
        // -----------------------------------------------------------------
        ConcurrentNavigableMap<String, String> tailInc = safe.tailMap("b", true);
        assertEquals("Inclusive tailMap from \"b\" should contain 2 entries", 2, tailInc.size());
        assertTrue("Should contain key \"b\"", tailInc.containsKey("b"));
        assertTrue("Should contain key \"c\"", tailInc.containsKey("c"));
        assertFalse("Should not contain key \"a\"", tailInc.containsKey("a"));
        assertFalse("Should not contain null key", tailInc.containsKey(null));

        // -----------------------------------------------------------------
        // 5️⃣  inclusive = false, fromKey = "b"
        // -----------------------------------------------------------------
        ConcurrentNavigableMap<String, String> tailExc = safe.tailMap("b", false);
        assertEquals("Exclusive tailMap from \"b\" should contain 1 entry", 1, tailExc.size());
        assertFalse("Should not contain key \"b\"", tailExc.containsKey("b"));
        assertTrue("Should contain key \"c\"", tailExc.containsKey("c"));
        assertFalse("Should not contain key \"a\"", tailExc.containsKey("a"));
        assertFalse("Should not contain null key", tailExc.containsKey(null));

        // -----------------------------------------------------------------
        // 6️⃣  inclusive = true, fromKey = null
        // -----------------------------------------------------------------
        ConcurrentNavigableMap<String, String> tailNullInc = safe.tailMap(null, true);
        assertEquals("Inclusive tailMap from null should contain all 4 entries", 4, tailNullInc.size());
        assertTrue("Should contain null key", tailNullInc.containsKey(null));
        assertTrue("Should contain key \"a\"", tailNullInc.containsKey("a"));
        assertTrue("Should contain key \"b\"", tailNullInc.containsKey("b"));
        assertTrue("Should contain key \"c\"", tailNullInc.containsKey("c"));

        // -----------------------------------------------------------------
        // 7️⃣  inclusive = false, fromKey = null
        // -----------------------------------------------------------------
        ConcurrentNavigableMap<String, String> tailNullExc = safe.tailMap(null, false);
        assertEquals("Exclusive tailMap from null should contain 3 entries (no null key)", 3, tailNullExc.size());
        assertFalse("Should not contain null key", tailNullExc.containsKey(null));
        assertTrue("Should contain key \"a\"", tailNullExc.containsKey("a"));
        assertTrue("Should contain key \"b\"", tailNullExc.containsKey("b"));
        assertTrue("Should contain key \"c\"", tailNullExc.containsKey("c"));

        // -----------------------------------------------------------------
        // 8️⃣  Verify that modifications on the returned view affect the original map
        // -----------------------------------------------------------------
        tailInc.remove("c");
        assertFalse("Original map should no longer contain \"c\" after removal via tailMap", safe.containsKey("c"));
        assertFalse("Internal map should no longer contain \"c\" after removal via tailMap", internal.containsKey("c"));

        // Ensure other keys remain untouched
        assertTrue("Original map should still contain \"b\"", safe.containsKey("b"));
        assertTrue("Original map should still contain null key", safe.containsKey(null));
    }
}
