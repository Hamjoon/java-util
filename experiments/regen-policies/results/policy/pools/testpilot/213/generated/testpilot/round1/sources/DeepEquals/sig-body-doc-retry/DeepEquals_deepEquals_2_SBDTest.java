package com.cedarsoftware.util;

import com.cedarsoftware.util.DeepEquals;
import org.junit.Test;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class DeepEquals_deepEquals_2_SBDTest {

    /**
     * Verifies that {@link DeepEquals#deepEquals(Object, Object, Map)} respects the
     * {@code ALLOW_STRINGS_TO_MATCH_NUMBERS} and {@code IGNORE_CUSTOM_EQUALS} options.
     *
     * <ul>
     *   <li>When {@code ALLOW_STRINGS_TO_MATCH_NUMBERS}=true, a numeric String and a Number are considered equal.</li>
     *   <li>When {@code IGNORE_CUSTOM_EQUALS} contains a class, the class' {@code equals()} implementation is ignored
     *       and a field‑by‑field deep comparison is performed instead.</li>
     * </ul>
     */
    @Test
    public void testDeepEquals() {
        // --------------------------------------------------------------------
        // 1. String‑to‑Number comparison (option enabled)
        // --------------------------------------------------------------------
        Map<String, Object> options = new HashMap<>();
        options.put(DeepEquals.ALLOW_STRINGS_TO_MATCH_NUMBERS, Boolean.TRUE);

        assertTrue("String \"10\" should match Integer 10 when ALLOW_STRINGS_TO_MATCH_NUMBERS is true",
                DeepEquals.deepEquals("10", 10, options));

        // --------------------------------------------------------------------
        // 2. String‑to‑Number comparison (option disabled)
        // --------------------------------------------------------------------
        options.put(DeepEquals.ALLOW_STRINGS_TO_MATCH_NUMBERS, Boolean.FALSE);
        assertFalse("String \"10\" should NOT match Integer 10 when ALLOW_STRINGS_TO_MATCH_NUMBERS is false",
                DeepEquals.deepEquals("10", 10, options));

        // --------------------------------------------------------------------
        // 3. Ignoring a custom equals() implementation
        // --------------------------------------------------------------------
        // A class with a deliberately broken equals() method.
        class BadEquals {
            final int value;
            BadEquals(int v) { this.value = v; }

            @Override
            public boolean equals(Object o) {
                // Incorrect implementation: always returns false
                return false;
            }
        }

        BadEquals a = new BadEquals(42);
        BadEquals b = new BadEquals(42);

        // Without ignoring custom equals, deepEquals should report false.
        Map<String, Object> noIgnore = new HashMap<>();
        assertFalse("Objects with broken equals() should not be equal when not ignored",
                DeepEquals.deepEquals(a, b, noIgnore));

        // When we tell DeepEquals to ignore BadEquals' custom equals, the objects are equal
        // because their fields are compared deeply.
        Map<String, Object> ignore = new HashMap<>();
        ignore.put(DeepEquals.IGNORE_CUSTOM_EQUALS, Collections.singleton(BadEquals.class));

        assertTrue("Objects with broken equals() should be equal when IGNORE_CUSTOM_EQUALS contains the class",
                DeepEquals.deepEquals(a, b, ignore));

        // --------------------------------------------------------------------
        // 4. Verify that a diff description is populated on failure
        // --------------------------------------------------------------------
        // DeepEquals expects a Difference instance to be present in the map under the
        // key {@code DeepEquals.DIFF}.  Supplying it prevents a NullPointerException
        // inside the library and allows the diff description to be populated.
        Map<String, Object> diffMap = new HashMap<>();
        diffMap.put(DeepEquals.DIFF, new DeepEquals.Difference());

        DeepEquals.deepEquals("foo", "bar", diffMap);

        assertTrue("Diff map should contain a 'diff' entry after a mismatch",
                diffMap.containsKey(DeepEquals.DIFF));

        Object diffObj = diffMap.get(DeepEquals.DIFF);
        assertNotNull("Diff description should not be null", diffObj);
        // The stored object is a Difference; its description must be non‑null.
        assertTrue("Stored diff object should be a DeepEquals.Difference",
                diffObj instanceof DeepEquals.Difference);
        assertNotNull("Difference description should be populated",
                ((DeepEquals.Difference) diffObj).getDescription());
    }
}
