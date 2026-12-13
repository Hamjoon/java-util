package com.cedarsoftware.util;

import com.cedarsoftware.util.MapUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.util.*;

public class MapUtilities_dupe_4_SBDTest {

    @Test
    public void testDupe() {
        // ----- arrange -----
        Map<Class<?>, Set<String>> original = new LinkedHashMap<>();
        Set<String> stringSet = new LinkedHashSet<>(Arrays.asList("alpha", "beta"));
        Set<String> intSet = new LinkedHashSet<>(Collections.singletonList("one"));
        original.put(String.class, stringSet);
        original.put(Integer.class, intSet);

        // ----- act & assert (unmodifiable = false) -----
        Map<Class<?>, Set<String>> copyMutable = MapUtilities.dupe(original, false);

        // different map instance
        assertNotSame("Returned map should be a new instance", original, copyMutable);
        // same keys
        assertEquals("Key set should be identical", original.keySet(), copyMutable.keySet());

        // each set should be a new instance but contain same elements
        for (Class<?> key : original.keySet()) {
            Set<String> originalSet = original.get(key);
            Set<String> copiedSet = copyMutable.get(key);
            assertNotSame("Set for key " + key + " should be a new instance", originalSet, copiedSet);
            assertEquals("Contents of set for key " + key + " should be equal", originalSet, copiedSet);
        }

        // modifications to original should not affect copy
        original.get(String.class).add("gamma");
        assertFalse("Copy should not reflect changes to original set",
                copyMutable.get(String.class).contains("gamma"));

        // modifications to copy should not affect original
        copyMutable.get(Integer.class).add("two");
        assertFalse("Original should not reflect changes to copy set",
                original.get(Integer.class).contains("two"));

        // ----- act & assert (unmodifiable = true) -----
        Map<Class<?>, Set<String>> copyUnmodifiable = MapUtilities.dupe(original, true);

        // map should be unmodifiable
        try {
            copyUnmodifiable.put(Double.class, new HashSet<>());
            fail("Map should be unmodifiable and throw UnsupportedOperationException on put");
        } catch (UnsupportedOperationException expected) {
            // expected
        }

        // each set should be unmodifiable
        for (Class<?> key : copyUnmodifiable.keySet()) {
            Set<String> set = copyUnmodifiable.get(key);
            try {
                set.add("newValue");
                fail("Set for key " + key + " should be unmodifiable and throw UnsupportedOperationException on add");
            } catch (UnsupportedOperationException expected) {
                // expected
            }
        }

        // data should still match original at the time of duplication
        assertThat(copyUnmodifiable.keySet(), is(original.keySet()));
        for (Class<?> key : original.keySet()) {
            assertThat(copyUnmodifiable.get(key), containsInAnyOrder(original.get(key).toArray()));
        }
    }
}
