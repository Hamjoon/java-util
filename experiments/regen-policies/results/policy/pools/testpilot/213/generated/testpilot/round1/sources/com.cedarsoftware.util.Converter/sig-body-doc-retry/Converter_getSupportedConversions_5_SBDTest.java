package com.cedarsoftware.util;

// Use this package and copy the imports your test needs.
import com.cedarsoftware.util.Converter;
import org.junit.Test;

import java.util.Map;
import java.util.Set;
import java.util.HashSet;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class Converter_getSupportedConversions_5_SBDTest {

    @Test
    public void testGetSupportedConversions() {
        // Obtain the conversion map twice – the two maps must be equal but not the same instance.
        Map<String, Set<String>> map1 = Converter.getSupportedConversions();
        Map<String, Set<String>> map2 = Converter.getSupportedConversions();

        // Basic sanity checks
        assertNotNull("The conversion map must not be null", map1);
        assertFalse("The conversion map should contain at least one entry", map1.isEmpty());

        // The two maps should be equal in content but distinct objects (defensive copy)
        assertEquals("Two calls should return equal maps", map1, map2);
        assertNotSame("Two calls should return different map instances", map1, map2);

        // Verify key and value types
        for (Map.Entry<String, Set<String>> entry : map1.entrySet()) {
            assertThat("Key must be a class name (String)", entry.getKey(), instanceOf(String.class));
            Set<String> targets = entry.getValue();
            assertNotNull("Target set must not be null", targets);
            assertThat("Target set must be a Set", targets, instanceOf(Set.class));
            // Each target must also be a class name (String)
            for (String target : targets) {
                assertThat("Target class name must be a String", target, instanceOf(String.class));
            }
        }

        // -----------------------------------------------------------------
        // The map returned by Converter.getSupportedConversions() is mutable,
        // but each call must return a fresh copy.  Verify that mutating the
        // first map does NOT affect the second map.
        // -----------------------------------------------------------------
        String newKey = "java.lang.Foo";
        Set<String> newValue = new HashSet<>();
        newValue.add("java.lang.Bar");
        map1.put(newKey, newValue);

        // map1 now contains the new entry
        assertTrue("map1 should contain the newly added key", map1.containsKey(newKey));
        assertEquals("map1 should contain the newly added value set", newValue, map1.get(newKey));

        // map2 must remain unchanged – it should NOT contain the new entry
        assertFalse("map2 must not be affected by modifications to map1", map2.containsKey(newKey));

        // -----------------------------------------------------------------
        // Verify that the target sets themselves are also defensive copies.
        // Changing a target set from map1 must not affect the same key in map2.
        // -----------------------------------------------------------------
        // Pick any existing key (guaranteed to exist because map1 is not empty)
        String anyKey = map1.keySet().iterator().next();
        Set<String> originalSetMap2 = map2.get(anyKey);
        // Ensure we have a mutable copy from map1
        Set<String> mutableSet = map1.get(anyKey);
        assertNotSame("Target set instances must be different objects", originalSetMap2, mutableSet);

        // Mutate the set obtained from map1
        mutableSet.add("java.lang.Baz");

        // The mutation should be visible in map1
        assertTrue("Mutated set should contain the new element in map1", map1.get(anyKey).contains("java.lang.Baz"));

        // But the same key in map2 must stay unchanged
        assertFalse("map2's target set must remain unchanged after mutating map1's set",
                originalSetMap2.contains("java.lang.Baz"));
    }
}
