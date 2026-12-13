package com.cedarsoftware.util;

import com.cedarsoftware.util.DeepEquals;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

/**
 * Tests for {@link DeepEquals#deepEquals(Object, Object, Map)} focusing on the
 * {@code IGNORE_CUSTOM_EQUALS} option.
 */
public class DeepEquals_deepEquals_2_SBDTest {

    /** Simple POJO with a custom {@code equals} that deliberately returns {@code false}. */
    static class MyClass {
        int value;

        MyClass(int value) {
            this.value = value;
        }

        // Custom equals that never considers two different instances equal
        @Override
        public boolean equals(Object o) {
            // Intentionally wrong: only true when same instance
            return this == o;
        }

        @Override
        public int hashCode() {
            return value;
        }
    }

    @Test
    public void testDeepEquals() {
        // Two distinct instances with identical field values
        MyClass a = new MyClass(42);
        MyClass b = new MyClass(42);

        // 1) Without any options DeepEquals should fall back to the custom equals()
        //    which returns false for distinct instances.
        assertFalse("DeepEquals without IGNORE_CUSTOM_EQUALS should respect custom equals",
                DeepEquals.deepEquals(a, b, Collections.emptyMap()));

        // 2) With IGNORE_CUSTOM_EQUALS set to a Set containing MyClass, DeepEquals must
        //    ignore the custom equals() and compare fields directly, yielding true.
        Map<String, Object> options = new HashMap<>();

        // DeepEquals expects the set to contain fully‑qualified class names (String), not Class objects.
        Set<String> ignoreSet = Collections.singleton(MyClass.class.getName());
        options.put("IGNORE_CUSTOM_EQUALS", ignoreSet);

        assertTrue("DeepEquals with IGNORE_CUSTOM_EQUALS should compare fields and return true",
                DeepEquals.deepEquals(a, b, options));
    }
}
