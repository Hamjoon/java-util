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
        // The usage set should now contain "a" (accessed) and "b" (added).
        Set<String> afterInform = tm.keysUsed();
        assertThat(afterInform, containsInAnyOrder("a", "b"));

        // "d" is not present in the wrapped map, but it should not cause an error.
        // It simply will not appear in the usage set because the map does not hold it.
        assertFalse(afterInform.contains("d"));

        // Expunge unused entries – only "c" should be removed.
        tm.expungeUnused();

        Map<String, Integer> wrapped = tm.getWrappedMap();
        assertTrue(wrapped.containsKey("a"));
        assertTrue(wrapped.containsKey("b"));
        assertFalse(wrapped.containsKey("c"));

        // After expunge, the usage set should still contain the used keys.
        Set<String> finalUsed = tm.keysUsed();
        assertThat(finalUsed, containsInAnyOrder("a", "b"));
    }
}
