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
 * Tests for {@link DeepEquals#deepEquals(Object, Object, Map)}.
 */
public class DeepEquals_deepEquals_2_SDTest {

    /** Simple POJO without a custom {@code equals()} implementation. */
    static class Simple {
        private final String name;
        private final int value;

        Simple(String name, int value) {
            this.name = name;
            this.value = value;
        }
    }

    /** POJO that overrides {@code equals()} to compare only the {@code name} field. */
    static class WithEquals {
        private final String name;
        private final int age;

        WithEquals(String name, int age) {
            this.name = name;
            this.age = age;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (!(o instanceof WithEquals)) return false;
            WithEquals that = (WithEquals) o;
            // custom logic: only compare name, ignore age
            return name != null ? name.equals(that.name) : that.name == null;
        }

        @Override
        public int hashCode() {
            return name != null ? name.hashCode() : 0;
        }
    }

    @Test
    public void testDeepEquals() {
        // 1. Verify that two distinct Simple instances with identical field values are deep‑equal.
        Simple s1 = new Simple("alpha", 42);
        Simple s2 = new Simple("alpha", 42);
        assertTrue("Simple objects with same field values should be deep equal",
                DeepEquals.deepEquals(s1, s2, Collections.emptyMap()));

        // 2. Verify that WithEquals objects are compared using their custom equals() by default.
        WithEquals w1 = new WithEquals("bob", 30);
        WithEquals w2 = new WithEquals("bob", 99); // different age, same name
        assertTrue("WithEquals objects should be considered equal via custom equals()",
                DeepEquals.deepEquals(w1, w2, Collections.emptyMap()));

        // 3. Verify that the IGNORE_CUSTOM_EQUALS option forces field‑by‑field comparison,
        //    causing the previous pair to be reported as not equal because ages differ.
        Map<String, Object> options = new HashMap<>();
        Set<Class<?>> ignoreSet = new HashSet<>();
        ignoreSet.add(WithEquals.class);
        options.put(DeepEquals.IGNORE_CUSTOM_EQUALS, ignoreSet);

        assertFalse("When custom equals is ignored, objects with different fields must not be deep equal",
                DeepEquals.deepEquals(w1, w2, options));
    }
}
