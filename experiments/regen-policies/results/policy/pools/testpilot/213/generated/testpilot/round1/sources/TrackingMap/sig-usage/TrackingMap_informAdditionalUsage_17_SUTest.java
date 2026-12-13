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
        // underlying map with three entries
        Map<String, Integer> source = new HashMap<>();
        source.put("a", 1);
        source.put("b", 2);
        source.put("c", 3);

        // create the tracking map wrapper
        TrackingMap<String, Integer> tm = new TrackingMap<>(source);

        // access one key directly – this should be recorded as used
        assertEquals(Integer.valueOf(1), tm.get("a"));

        // collection that represents additional usage (includes a key that exists
        // and one that does NOT exist in the underlying map)
        Collection<String> additional = Arrays.asList("b", "d");

        // ----- act -----------------------------------------------------------
        // merge the additional usage information
        tm.informAdditionalUsage(additional);

        // ----- assert --------------------------------------------------------
        // the set of used keys must contain the directly accessed key ("a")
        // and the additional key that exists in the map ("b").
        // The non‑existent key ("d") should be ignored for the purpose of usage.
        Set<String> used = tm.keysUsed();
        assertThat("used keys should contain a and b", used, containsInAnyOrder("a", "b"));
        assertThat("used keys should not contain c", used, not(hasItem("c")));
        assertThat("used keys should not contain d", used, not(hasItem("d")));

        // After expunging unused entries, only the used entries should remain.
        tm.expungeUnused();
        Map<String, Integer> remaining = tm.getWrappedMap();

        assertThat("remaining map should contain only a and b",
                remaining.keySet(), containsInAnyOrder("a", "b"));
        assertThat("value for a should be unchanged", remaining.get("a"), is(1));
        assertThat("value for b should be unchanged", remaining.get("b"), is(2));
        assertFalse("c should have been removed", remaining.containsKey("c"));
        assertFalse("d was never present, should still be absent", remaining.containsKey("d"));
    }
}
