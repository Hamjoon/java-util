package com.cedarsoftware.util;

import com.cedarsoftware.util.ClassUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class ClassUtilities_isPrimitive_4_SBDTest {

    @Test
    public void testIsPrimitive() {
        // primitive types
        assertTrue("int should be primitive", ClassUtilities.isPrimitive(int.class));
        assertTrue("boolean should be primitive", ClassUtilities.isPrimitive(boolean.class));
        assertTrue("double should be primitive", ClassUtilities.isPrimitive(double.class));

        // wrapper types (treated as primitives by the utility)
        assertTrue("Integer should be considered primitive", ClassUtilities.isPrimitive(Integer.class));
        assertTrue("Boolean should be considered primitive", ClassUtilities.isPrimitive(Boolean.class));
        assertTrue("Double should be considered primitive", ClassUtilities.isPrimitive(Double.class));

        // non‑primitive types
        assertFalse("String should not be primitive", ClassUtilities.isPrimitive(String.class));
        assertFalse("Object should not be primitive", ClassUtilities.isPrimitive(Object.class));
        assertFalse("Void should not be primitive (unless explicitly added)", ClassUtilities.isPrimitive(Void.class));

        // null handling – the implementation uses c.isPrimitive() which throws NPE
        try {
            ClassUtilities.isPrimitive(null);
            fail("Expected NullPointerException when passing null");
        } catch (NullPointerException expected) {
            // expected behavior
        }
    }
}
