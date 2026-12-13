package com.cedarsoftware.util;

import com.cedarsoftware.util.ClassUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class ClassUtilities_isPrimitive_4_SBDUTest {

    @Test
    public void testIsPrimitive() {
        // primitive types
        assertTrue("int should be primitive", ClassUtilities.isPrimitive(int.class));
        assertTrue("boolean should be primitive", ClassUtilities.isPrimitive(boolean.class));
        assertTrue("double should be primitive", ClassUtilities.isPrimitive(double.class));

        // wrapper types (treated as primitives by the utility)
        assertTrue("Integer wrapper should be primitive", ClassUtilities.isPrimitive(Integer.class));
        assertTrue("Boolean wrapper should be primitive", ClassUtilities.isPrimitive(Boolean.class));
        assertTrue("Double wrapper should be primitive", ClassUtilities.isPrimitive(Double.class));

        // non‑primitive types
        assertFalse("String should not be primitive", ClassUtilities.isPrimitive(String.class));
        assertFalse("Object should not be primitive", ClassUtilities.isPrimitive(Object.class));
        assertFalse("List should not be primitive", ClassUtilities.isPrimitive(java.util.List.class));

        // null argument should throw NPE (as per Class.isPrimitive contract)
        try {
            ClassUtilities.isPrimitive(null);
            fail("Calling isPrimitive(null) should throw NullPointerException");
        } catch (NullPointerException expected) {
            // expected behavior
        }
    }
}
