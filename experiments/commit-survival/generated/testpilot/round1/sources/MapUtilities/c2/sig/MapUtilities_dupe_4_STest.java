package com.cedarsoftware.util;

import com.cedarsoftware.util.MapUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.util.*;

public class MapUtilities_dupe_4_STest {

    @Test
    public void testDupe() {
        // -----------------------------------------------------------------
        // 1. Build an original mutable map with mutable sets
        // -----------------------------------------------------------------
        Map<Class<?>, Set<String>> original = new HashMap<>();
        Set<String> stringSet = new HashSet<>(Arrays.asList("alpha", "beta"));
        Set<String> integerSet = new HashSet<>(Collections.singletonList("42"));
        original.put(String.class, stringSet);
        original.put(Integer.class, integerSet);

        // -----------------------------------------------------------------
        // 2. Duplicate with unmodifiable = true
        // -----------------------------------------------------------------
        Map<Class<?>, Set<String>> dupUnmod = MapUtilities.dupe(original, true);

        // The duplicate must be a different map instance but equal in content
        assertNotSame("Duplicate map should be a new instance", original, dupUnmod);
        assertEquals("Duplicate map should contain the same entries", original, dupUnmod);

        // The sets inside the duplicate must also be new instances
        for (Class<?> key : original.keySet()) {
            Set<String> origSet = original.get(key);
            Set<String> dupSet = dupUnmod.get(key);
            assertNotSame("Set for key " + key + " should be a new instance", origSet, dupSet);
            assertEquals("Set contents should be equal for key " + key, origSet, dupSet);
        }

        // The duplicate map must be unmodifiable
        try {
            dupUnmod.put(Double.class, new HashSet<>(Collections.singletonList("3.14")));
            fail("Expected UnsupportedOperationException when modifying unmodifiable duplicate map");
        } catch (UnsupportedOperationException ignored) {
        }

        // The sets inside the duplicate map must also be unmodifiable
        try {
            dupUnmod.get(String.class).add("gamma");
            fail("Expected UnsupportedOperationException when modifying unmodifiable set inside duplicate map");
        } catch (UnsupportedOperationException ignored) {
        }

        // -----------------------------------------------------------------
        // 3. Verify that changes to the original after duplication do NOT affect the duplicate
        // -----------------------------------------------------------------
        original.put(Double.class, new HashSet<>(Collections.singletonList("3.14")));
        stringSet.add("gamma"); // mutate original set

        assertFalse("Duplicate map should not see new key added to original", dupUnmod.containsKey(Double.class));
        assertFalse("Duplicate set should not see element added to original set", dupUnmod.get(String.class).contains("gamma"));

        // -----------------------------------------------------------------
        // 4. Duplicate with unmodifiable = false and verify mutability
        // -----------------------------------------------------------------
        Map<Class<?>, Set<String>> dupMod = MapUtilities.dupe(original, false);

        // Should be mutable
        dupMod.put(Long.class, new HashSet<>(Collections.singletonList("1234567890")));
        assertTrue("Mutable duplicate should accept new entries", dupMod.containsKey(Long.class));

        // Its internal sets should also be mutable
        dupMod.get(Integer.class).add("99");
        assertTrue("Mutable duplicate's internal set should accept new elements", dupMod.get(Integer.class).contains("99"));
    }
}
