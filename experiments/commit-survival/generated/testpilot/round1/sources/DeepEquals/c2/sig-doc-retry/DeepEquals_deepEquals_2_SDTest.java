package com.cedarsoftware.util;

import com.cedarsoftware.util.DeepEquals;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

/**
 * Tests for {@link DeepEquals#deepEquals(Object, Object, Map)} focusing on the
 * {@code IGNORE_CUSTOM_EQUALS} option.
 */
public class DeepEquals_deepEquals_2_SDTest {

    /** Simple POJO with a deliberately “bad” equals implementation. */
    static class BadEquals {
        final int value;

        BadEquals(int value) {
            this.value = value;
        }

        /** Custom equals that only returns true for the exact same instance. */
        @Override
        public boolean equals(Object o) {
            return this == o;
        }

        @Override
        public int hashCode() {
            return value;
        }
    }

    @Test
    public void testDeepEquals() {
        BadEquals a = new BadEquals(42);
        BadEquals b = new BadEquals(42);

        // Sanity check: the custom equals reports false because they are different instances.
        assertFalse("Custom equals should be false for distinct instances", a.equals(b));

        // Without any options DeepEquals should honour the custom equals and therefore return false.
        boolean defaultResult = DeepEquals.deepEquals(a, b, Collections.emptyMap());
        assertFalse("deepEquals without IGNORE_CUSTOM_EQUALS should be false", defaultResult);

        // Prepare options to ignore the custom equals for BadEquals.
        Set<Class<?>> ignoreSet = new HashSet<>();
        ignoreSet.add(BadEquals.class);
        Map<String, Object> options = new HashMap<>();
        // Use the constant defined in DeepEquals for the option key.
        options.put(DeepEquals.IGNORE_CUSTOM_EQUALS, ignoreSet);

        // With the option set, DeepEquals should compare fields and return true.
        boolean ignoredResult = DeepEquals.deepEquals(a, b, options);
        assertTrue("deepEquals with IGNORE_CUSTOM_EQUALS should be true", ignoredResult);
    }
}
