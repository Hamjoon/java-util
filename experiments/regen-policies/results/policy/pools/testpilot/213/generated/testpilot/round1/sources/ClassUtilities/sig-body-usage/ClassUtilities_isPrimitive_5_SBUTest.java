package com.cedarsoftware.util;

import com.cedarsoftware.util.ClassUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class ClassUtilities_isPrimitive_5_SBUTest {

    @Test
    public void testIsPrimitive() {
        // primitive types
        assertTrue("int should be primitive", ClassUtilities.isPrimitive(int.class));
        assertTrue("boolean should be primitive", ClassUtilities.isPrimitive(boolean.class));
        assertTrue("void should be primitive", ClassUtilities.isPrimitive(void.class));

        // primitive wrapper types
        assertTrue("Integer should be considered primitive", ClassUtilities.isPrimitive(Integer.class));
        assertTrue("Boolean should be considered primitive", ClassUtilities.isPrimitive(Boolean.class));
        assertTrue("Void should be considered primitive", ClassUtilities.isPrimitive(Void.class));
        assertTrue("Double should be considered primitive", ClassUtilities.isPrimitive(Double.class));
        assertTrue("Character should be considered primitive", ClassUtilities.isPrimitive(Character.class));

        // non‑primitive, non‑wrapper types
        assertFalse("String should NOT be primitive", ClassUtilities.isPrimitive(String.class));
        assertFalse("Object should NOT be primitive", ClassUtilities.isPrimitive(Object.class));
        assertFalse("ArrayList should NOT be primitive", ClassUtilities.isPrimitive(java.util.ArrayList.class));

        // null argument should throw NPE
        try {
            ClassUtilities.isPrimitive(null);
            fail("Calling isPrimitive(null) should throw NullPointerException");
        } catch (NullPointerException expected) {
            // expected behavior
        }
    }
}
