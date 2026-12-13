package com.cedarsoftware.util;

import com.cedarsoftware.util.MapUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.util.*;

public class MapUtilities_dupe_4_STest {

    @Test
    public void testDupe() {
        // ----- arrange -----
        // Create a map with Class keys and Set<String> values
        Map<Class<?>, Set<String>> original = new HashMap<>();
        Set<String> stringSet = new HashSet<>(Arrays.asList("a", "b"));
        Set<String> integerSet = new HashSet<>(Arrays.asList("1", "2"));
        original.put(String.class, stringSet);
        original.put(Integer.class, integerSet);

        // ----- act -----
        // Duplicate without making the result unmodifiable
        Map<Class<?>, Set<String>> copyMutable = MapUtilities.dupe(original, false);

        // ----- assert mutable copy -----
        // The copy should be equal but not the same instance
        assertNotSame("The duplicated map should be a new instance", original, copyMutable);
        assertEquals("The duplicated map should be equal to the original", original, copyMutable);

        // The sets inside the map should also be new instances
        for (Class<?> key : original.keySet()) {
            Set<String> originalSet = original.get(key);
            Set<String> copiedSet = copyMutable.get(key);
            assertNotSame("Set for key " + key + " should be a new instance", originalSet, copiedSet);
            assertEquals("Set contents should be equal for key " + key, originalSet, copiedSet);
        }

        // Modifying the original map or its sets must not affect the copy
        original.put(Double.class, new HashSet<>(Collections.singletonList("pi")));
        stringSet.add("c");
        assertFalse("Copy should not contain newly added key", copyMutable.containsKey(Double.class));
        assertFalse("Copy's String set should not contain newly added element", copyMutable.get(String.class).contains("c"));

        // ----- act -----
        // Duplicate making the result unmodifiable
        Map<Class<?>, Set<String>> copyUnmodifiable = MapUtilities.dupe(original, true);

        // ----- assert unmodifiable copy -----
        // The map itself must be unmodifiable
        assertThrows(UnsupportedOperationException.class, () -> copyUnmodifiable.put(Long.class, new HashSet<>()));
        assertThrows(UnsupportedOperationException.class, () -> copyUnmodifiable.remove(String.class));

        // The map should still contain the same entries as the original at the time of duplication
        assertEquals("Unmodifiable copy should have same size as original", original.size(), copyUnmodifiable.size());
        assertThat(copyUnmodifiable.keySet(), Matchers.containsInAnyOrder(original.keySet().toArray()));

        // The sets inside the unmodifiable map are expected to be mutable (the contract of dupe does not guarantee they are unmodifiable)
        // but they must be independent copies.
        Set<String> copyUnmodifiableStringSet = copyUnmodifiable.get(String.class);
        assertNotSame("Inner set should be a new instance", stringSet, copyUnmodifiableStringSet);
        // Changing the original set must not affect the copy
        stringSet.add("d");
        assertFalse("Copy's inner set must not reflect changes to original set", copyUnmodifiableStringSet.contains("d"));
    }
}
