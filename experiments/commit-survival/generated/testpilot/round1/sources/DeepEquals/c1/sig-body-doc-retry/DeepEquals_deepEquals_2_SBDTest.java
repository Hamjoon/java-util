package com.cedarsoftware.util;

import com.cedarsoftware.util.DeepEquals;
import org.junit.Test;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import static org.junit.Assert.*;

public class DeepEquals_deepEquals_2_SBDTest {

    /**
     * Simple bean with a deliberately broken {@code equals} implementation.
     * The {@code equals} method always returns {@code false} even when the
     * field values are identical. This allows us to verify that the
     * {@code IGNORE_CUSTOM_EQUALS} option forces {@code DeepEquals} to fall
     * back to field‑by‑field comparison.
     */
    static class MyBean {
        int value;

        MyBean(int value) {
            this.value = value;
        }

        @Override
        public boolean equals(Object o) {
            // Intentionally broken: never consider two instances equal
            return false;
        }

        @Override
        public int hashCode() {
            return value;
        }
    }

    @Test
    public void testDeepEquals() {
        // Two distinct instances with identical field values
        MyBean a = new MyBean(42);
        MyBean b = new MyBean(42);

        // 1️⃣ Without any options DeepEquals should delegate to the custom equals()
        //    which always returns false → deepEquals must be false.
        assertFalse("deepEquals should respect the broken custom equals()",
                DeepEquals.deepEquals(a, b, Collections.emptyMap()));

        // 2️⃣ With IGNORE_CUSTOM_EQUALS option, DeepEquals must ignore the custom
        //    equals() and compare fields directly → deepEquals should be true.
        Set<Class<?>> ignored = Collections.singleton(MyBean.class);
        Map<String, Object> options = new HashMap<>();
        options.put("IGNORE_CUSTOM_EQUALS", ignored);

        assertTrue("deepEquals should ignore the custom equals() when option is set",
                DeepEquals.deepEquals(a, b, options));

        // 3️⃣ Verify that the option works for a different class that does not
        //    override equals (control case). Use a plain Integer which has a
        //    proper equals implementation; the option should have no effect.
        Integer x = 7;
        Integer y = 7;
        assertTrue("deepEquals should return true for equal Integers even without options",
                DeepEquals.deepEquals(x, y, Collections.emptyMap()));
        assertTrue("deepEquals should still return true for equal Integers with the option present",
                DeepEquals.deepEquals(x, y, options));
    }
}
