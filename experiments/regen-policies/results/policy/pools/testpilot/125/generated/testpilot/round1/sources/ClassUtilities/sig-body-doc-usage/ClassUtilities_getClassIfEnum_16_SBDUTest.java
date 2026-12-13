package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class ClassUtilities_getClassIfEnum_16_SBDUTest {

    // Simple enum for testing
    private enum MyEnum {
        ONE, TWO;

        // static nested class – its enclosing class is the enum itself
        static class InnerStatic { }
    }

    // Regular (non‑enum) class
    private static class RegularClass { }

    @Test
    public void testGetClassIfEnum() {
        // 1. Null input should yield null
        assertNull("Null input must return null", ClassUtilities.getClassIfEnum(null));

        // 2. Direct enum class should be returned unchanged
        assertEquals("Enum class should be returned as‑is",
                MyEnum.class, ClassUtilities.getClassIfEnum(MyEnum.class));

        // 3. A static nested class inside an enum should resolve to the enclosing enum
        assertEquals("Nested class of an enum should resolve to the enum",
                MyEnum.class, ClassUtilities.getClassIfEnum(MyEnum.InnerStatic.class));

        // 4. A regular class with no enum relationship must return null
        assertNull("Non‑enum class must return null", ClassUtilities.getClassIfEnum(RegularClass.class));

        // 5. java.lang.Enum itself is explicitly excluded
        assertNull("java.lang.Enum must be excluded", ClassUtilities.getClassIfEnum(Enum.class));
    }
}
