package com.cedarsoftware.util;

import com.cedarsoftware.util.DeepEquals;
import org.junit.Test;
import static org.junit.Assert.*;

public class DeepEquals_hasCustomEquals_3_STest {

    @Test
    public void testHasCustomEquals() {
        // Standard JDK classes that override Object.equals()
        assertTrue("String should have a custom equals()", DeepEquals.hasCustomEquals(String.class));
        assertTrue("Integer should have a custom equals()", DeepEquals.hasCustomEquals(Integer.class));

        // The base Object class does NOT have a custom equals()
        assertFalse("Object should NOT have a custom equals()", DeepEquals.hasCustomEquals(Object.class));

        // A user‑defined class without an equals override
        class NoEquals {}
        assertFalse("NoEquals should NOT have a custom equals()", DeepEquals.hasCustomEquals(NoEquals.class));

        // A user‑defined class that overrides equals()
        class WithEquals {
            @Override
            public boolean equals(Object o) {
                return this == o;
            }
        }
        assertTrue("WithEquals should have a custom equals()", DeepEquals.hasCustomEquals(WithEquals.class));
    }
}
