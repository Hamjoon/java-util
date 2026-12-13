package com.cedarsoftware.util;

import com.cedarsoftware.util.DeepEquals;
import com.cedarsoftware.util.DeepEquals.Difference;
import org.junit.Test;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

import static org.junit.Assert.*;

public class DeepEquals_deepEquals_2_SDTest {

    /** Simple class with a custom equals that deliberately returns false for unequal values. */
    static class Foo {
        final int value;
        Foo(int v) { this.value = v; }

        @Override
        public boolean equals(Object o) {
            // Intentionally *incorrect* – only returns true when the same instance is compared.
            return this == o;
        }
    }

    @Test
    public void testDeepEquals() {
        // --------------------------------------------------------------------
        // 1. Verify that custom equals is respected when no ignore option is set.
        // --------------------------------------------------------------------
        Foo fooA = new Foo(1);
        Foo fooB = new Foo(1); // same logical state but different instance
        Map<String, Object> optsNoIgnore = new HashMap<>();

        // DeepEquals expects a Difference object under the key DeepEquals.DIFF
        Difference diffNoIgnore = new Difference();
        optsNoIgnore.put(DeepEquals.DIFF, diffNoIgnore);

        boolean resultWithoutIgnore = DeepEquals.deepEquals(fooA, fooB, optsNoIgnore);
        assertFalse("Custom equals should cause inequality when not ignored", resultWithoutIgnore);
        // The method records the diff description in the Difference object when false.
        assertNotNull("Difference description should be populated on failure",
                diffNoIgnore.getDescription());

        // --------------------------------------------------------------------
        // 2. Verify that the IGNORE_CUSTOM_EQUALS option makes the comparison succeed.
        // --------------------------------------------------------------------
        Map<String, Object> optsIgnore = new HashMap<>();
        // DeepEquals.IGNORE_CUSTOM_EQUALS expects a Collection<Class<?>>.
        Set<Class<?>> ignoreSet = Collections.singleton(Foo.class);
        optsIgnore.put(DeepEquals.IGNORE_CUSTOM_EQUALS, ignoreSet);

        // Provide a Difference placeholder – it should remain empty after a successful compare.
        Difference diffIgnore = new Difference();
        optsIgnore.put(DeepEquals.DIFF, diffIgnore);

        boolean resultWithIgnore = DeepEquals.deepEquals(fooA, fooB, optsIgnore);
        assertTrue("Ignoring custom equals for Foo should make the objects equal", resultWithIgnore);
        // No diff description should be set when the comparison succeeds.
        assertNull("Difference description should be null on success", diffIgnore.getDescription());

        // --------------------------------------------------------------------
        // 3. Verify that ALLOW_STRINGS_TO_MATCH_NUMBERS enables cross‑type numeric comparison.
        // --------------------------------------------------------------------
        Map<String, Object> optsStringNumber = new HashMap<>();
        optsStringNumber.put(DeepEquals.ALLOW_STRINGS_TO_MATCH_NUMBERS, Boolean.TRUE);
        assertTrue("String \"10\" should match Integer 10 when ALLOW_STRINGS_TO_MATCH_NUMBERS is true",
                DeepEquals.deepEquals("10", 10, optsStringNumber));

        // --------------------------------------------------------------------
        // 4. Verify that the same option set does NOT allow the match when disabled.
        // --------------------------------------------------------------------
        Map<String, Object> optsStringNumberDisabled = new HashMap<>();
        optsStringNumberDisabled.put(DeepEquals.ALLOW_STRINGS_TO_MATCH_NUMBERS, Boolean.FALSE);
        assertFalse("String \"10\" should NOT match Integer 10 when ALLOW_STRINGS_TO_MATCH_NUMBERS is false",
                DeepEquals.deepEquals("10", 10, optsStringNumberDisabled));
    }
}
