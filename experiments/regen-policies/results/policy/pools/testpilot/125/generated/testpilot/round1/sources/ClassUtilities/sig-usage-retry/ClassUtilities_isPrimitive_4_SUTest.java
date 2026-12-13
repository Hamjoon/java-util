package com.cedarsoftware.util;

import com.cedarsoftware.util.ClassUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class ClassUtilities_isPrimitive_4_SUTest {

    @Test
    public void testIsPrimitive() {
        // Primitive types – should be true
        assertTrue("int primitive", ClassUtilities.isPrimitive(int.class));
        assertTrue("boolean primitive", ClassUtilities.isPrimitive(boolean.class));
        assertTrue("double primitive", ClassUtilities.isPrimitive(double.class));
        assertTrue("void primitive", ClassUtilities.isPrimitive(void.class));

        // Wrapper types – according to the library comment they are treated as primitive,
        // except for Void which the current implementation does NOT treat as primitive.
        assertTrue("Integer wrapper", ClassUtilities.isPrimitive(Integer.class));
        assertTrue("Boolean wrapper", ClassUtilities.isPrimitive(Boolean.class));
        assertTrue("Double wrapper", ClassUtilities.isPrimitive(Double.class));
        // Void wrapper is *not* considered primitive by the current implementation
        assertFalse("Void wrapper", ClassUtilities.isPrimitive(Void.class));

        // Non‑primitive types – should be false
        assertFalse("String is not primitive", ClassUtilities.isPrimitive(String.class));
        assertFalse("Object is not primitive", ClassUtilities.isPrimitive(Object.class));
        assertFalse("List is not primitive", ClassUtilities.isPrimitive(java.util.List.class));

        // Null handling – the method is expected to return false rather than throw
        // (if the implementation throws NPE the test will fail, indicating a contract change)
        assertFalse("null should be treated as non‑primitive", ClassUtilities.isPrimitive(null));
    }
}
