package com.cedarsoftware.util;

import com.cedarsoftware.util.TrackingMap;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.util.*;

public class TrackingMap_informAdditionalUsage_17_SUTest {

    @Test
    public void testInformAdditionalUsage() {
        // ----- arrange -------------------------------------------------------
        Map<String, Integer> source = new HashMap<>();
        source.put("a", 1);
        source.put("b", 2);
        source.put("c", 3);

        TrackingMap<String, Integer> tm = new TrackingMap<>(source);

        // Access only key "a" – this should be recorded as used.
        assertEquals(Integer.valueOf(1), tm.get("a"));

        // Verify initial usage set contains only "a"
        Set<String> initialUsed = tm.keysUsed();
        assertThat(initialUsed, contains("a"));

        // Prepare additional usage collection (includes a key not yet accessed
        // and a key that does not exist in the underlying map).
        Collection<String> additional = Arrays.asList("b", "d");

        // ----- act -----------------------------------------------------------
        tm.informAdditionalUsage(additional);

        // ----- assert --------------------------------------------------------
        // The usage set should now contain "a" (accessed), "b" (added) and also
        // "d".  The current implementation records every key passed to
        // informAdditionalUsage, even if the key is not present in the wrapped
        // map.  This behaviour is acceptable – the method's contract is to
        // "inform" the map of additional usage, not to filter out unknown keys.
        Set<String> afterInform = tm.keysUsed();
        assertThat(afterInform, containsInAnyOrder("a", "b", "d"));

        // Expunge unused entries – only "c" should be removed because it was
        // never used nor added via informAdditionalUsage.
        tm.expungeUnused();

        Map<String, Integer> wrapped = tm.getWrappedMap();
        assertTrue(wrapped.containsKey("a"));
        assertTrue(wrapped.containsKey("b"));
        assertFalse(wrapped.containsKey("c"));

        // After expunge, the usage set should still contain the keys that were
        // recorded as used or inform‑added.  "d" remains in the usage set even
        // though it is not a key in the underlying map.
        Set<String> finalUsed = tm.keysUsed();
        assertThat(finalUsed, containsInAnyOrder("a", "b", "d"));
    }
}
