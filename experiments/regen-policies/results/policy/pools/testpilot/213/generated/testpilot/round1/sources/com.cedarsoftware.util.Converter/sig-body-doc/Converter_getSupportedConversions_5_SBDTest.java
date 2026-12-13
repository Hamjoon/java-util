package com.cedarsoftware.util;

// Use this package and copy the imports your test needs.
import com.cedarsoftware.util.Converter;
import org.junit.Test;

import java.util.Map;
import java.util.Set;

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

        // The returned map should be unmodifiable – attempts to modify must throw
        try {
            map1.put("java.lang.Foo", Set.of("java.lang.Bar"));
            fail("Expected UnsupportedOperationException when modifying the conversion map");
        } catch (UnsupportedOperationException ignored) {
            // expected
        }

        // Likewise, the target sets themselves should be unmodifiable
        String anyKey = map1.keySet().iterator().next();
        Set<String> anyTargetSet = map1.get(anyKey);
        try {
            anyTargetSet.add("java.lang.Baz");
            fail("Expected UnsupportedOperationException when modifying a target set");
        } catch (UnsupportedOperationException ignored) {
            // expected
        }
    }
}
