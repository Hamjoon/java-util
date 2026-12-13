package com.cedarsoftware.util;

import com.cedarsoftware.util.ClassUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class ClassUtilities_getClassIfEnum_16_SUTest {

    // Simple enum without constant‑specific class bodies
    private enum SimpleEnum { ONE, TWO }

    // Enum with a constant‑specific class body (creates a subclass for ONE)
    private enum ComplexEnum {
        ONE {
            @Override public String toString() { return "ONE subclass"; }
        },
        TWO
    }

    @Test
    public void testGetClassIfEnum() {
        // Direct enum class should be returned unchanged
        assertEquals(SimpleEnum.class, ClassUtilities.getClassIfEnum(SimpleEnum.class));

        // Enum constant's runtime class (no subclass) should resolve to the enum type
        assertEquals(SimpleEnum.class, ClassUtilities.getClassIfEnum(SimpleEnum.ONE.getClass()));

        // Enum constant with a constant‑specific class body creates a subclass;
        // the utility should walk up to the declaring enum type.
        assertEquals(ComplexEnum.class, ClassUtilities.getClassIfEnum(ComplexEnum.ONE.getClass()));

        // Non‑enum types must yield null
        assertNull(ClassUtilities.getClassIfEnum(String.class));

        // Null input must also yield null (defensive check)
        assertNull(ClassUtilities.getClassIfEnum(null));
    }
}
