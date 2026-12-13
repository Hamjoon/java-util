package com.cedarsoftware.util;

import com.cedarsoftware.util.MapUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.util.*;

public class MapUtilities_dupe_4_SBDTest {

    @Test
    public void testDupe() {
        // ----- set up original map -----
        Map<Class<?>, Set<Object>> original = new LinkedHashMap<>();

        Set<Object> stringSet = new LinkedHashSet<>(Arrays.asList("alpha", "beta"));
        Set<Object> integerSet = new LinkedHashSet<>(Arrays.asList(1, 2));

        original.put(String.class, stringSet);
        original.put(Integer.class, integerSet);

        // ----- duplicate with mutable flag -----
        Map<Class<?>, Set<Object>> dupMutable = MapUtilities.dupe(original, false);

        // map itself is a new instance
        assertNotSame("Duplicated map should be a different instance", original, dupMutable);
        assertEquals("Duplicated map should have same size", original.size(), dupMutable.size());

        // each entry's set is a new instance but equal in content
        for (Class<?> key : original.keySet()) {
            assertTrue("Duplicated map should contain key " + key, dupMutable.containsKey(key));
            Set<Object> originalSet = original.get(key);
            Set<Object> dupSet = dupMutable.get(key);
            assertNotSame("Set for key " + key + " should be a new instance", originalSet, dupSet);
            assertEquals("Set contents for key " + key + " should be equal", originalSet, dupSet);
        }

        // modifications to original should not affect duplicate
        stringSet.add("gamma");
        assertFalse("Duplicate set should not reflect changes to original", dupMutable.get(String.class).contains("gamma"));

        // duplicate map is mutable
        Set<Object> newSet = new LinkedHashSet<>(Collections.singleton("new"));
        dupMutable.put(Double.class, newSet);
        assertTrue("Mutable duplicate should allow new entries", dupMutable.containsKey(Double.class));

        // ----- duplicate with unmodifiable flag -----
        // use a fresh original to avoid side‑effects from previous mutation
        Map<Class<?>, Set<Object>> freshOriginal = new LinkedHashMap<>();
        freshOriginal.put(String.class, new LinkedHashSet<>(Arrays.asList("x", "y")));
        freshOriginal.put(Integer.class, new LinkedHashSet<>(Arrays.asList(10, 20)));

        Map<Class<?>, Set<Object>> dupUnmodifiable = MapUtilities.dupe(freshOriginal, true);

        // map should be unmodifiable
        assertThrows(UnsupportedOperationException.class, () -> dupUnmodifiable.put(Long.class, Collections.emptySet()));

        // each set should be unmodifiable and contain the same elements
        for (Class<?> key : freshOriginal.keySet()) {
            Set<Object> originalSet = freshOriginal.get(key);
            Set<Object> dupSet = dupUnmodifiable.get(key);
            assertEquals("Unmodifiable duplicate set should have same contents", originalSet, dupSet);
            assertThrows(UnsupportedOperationException.class, () -> dupSet.add(new Object()));
        }
    }
}
