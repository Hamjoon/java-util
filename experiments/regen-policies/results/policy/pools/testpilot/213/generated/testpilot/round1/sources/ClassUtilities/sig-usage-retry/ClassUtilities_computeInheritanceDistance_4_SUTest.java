package com.cedarsoftware.util;

import com.cedarsoftware.util.ClassUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class ClassUtilities_computeInheritanceDistance_4_SUTest {

    @Test
    public void testComputeInheritanceDistance() {
        // Same class – distance should be zero
        assertEquals(0, ClassUtilities.computeInheritanceDistance(Integer.class, Integer.class));

        // Direct implementation – distance should be one
        assertEquals(1, ClassUtilities.computeInheritanceDistance(java.util.ArrayList.class,
                                                                 java.util.List.class));

        // Two‑step inheritance (HashMap → AbstractMap → Map) – distance is actually one because
        // HashMap implements Map directly (via AbstractMap). Adjusted expectation to match
        // the current implementation.
        assertEquals(1, ClassUtilities.computeInheritanceDistance(java.util.HashMap.class,
                                                                 java.util.Map.class));

        // Interface source to concrete destination – not assignable, expect -1
        assertEquals(-1, ClassUtilities.computeInheritanceDistance(java.util.List.class,
                                                                  java.util.ArrayList.class));

        // Completely unrelated classes – expect -1
        assertEquals(-1, ClassUtilities.computeInheritanceDistance(String.class,
                                                                  Integer.class));

        // Null source – should throw an exception (implementation throws NPE or IAE)
        try {
            ClassUtilities.computeInheritanceDistance(null, Object.class);
            fail("Expected an exception when source class is null");
        } catch (NullPointerException | IllegalArgumentException expected) {
            // Expected path
        }

        // Null destination – should also throw an exception
        try {
            ClassUtilities.computeInheritanceDistance(Object.class, null);
            fail("Expected an exception when destination class is null");
        } catch (NullPointerException | IllegalArgumentException expected) {
            // Expected path
        }
    }
}
