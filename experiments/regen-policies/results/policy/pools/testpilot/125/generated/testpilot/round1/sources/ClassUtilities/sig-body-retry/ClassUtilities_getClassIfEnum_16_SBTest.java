package com.cedarsoftware.util;

import com.cedarsoftware.util.ClassUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class ClassUtilities_getClassIfEnum_16_SBTest {

    // Simple top‑level enum
    static enum TopEnum { ONE, TWO }

    // Regular (non‑enum) class
    static class Regular {}

    // Outer class containing a nested enum and a non‑enum inner class
    static class Outer {
        enum NestedEnum { A, B }
        static class Inner {}
    }

    @Test
    public void testGetClassIfEnum() {
        // null input should yield null
        assertNull(ClassUtilities.getClassIfEnum(null));

        // Direct enum class should be returned unchanged
        assertEquals(TopEnum.class, ClassUtilities.getClassIfEnum(TopEnum.class));
        assertEquals(Outer.NestedEnum.class, ClassUtilities.getClassIfEnum(Outer.NestedEnum.class));

        // Non‑enum class should return null
        assertNull(ClassUtilities.getClassIfEnum(Regular.class));

        // A non‑enum inner class whose enclosing class is an enum should NOT be considered an enum
        // (the method only returns the class itself if it is an enum)
        class EnumEnclosing {
            enum InnerEnum { X, Y }
            class InnerNonEnum {}
        }
        Class<?> innerNonEnumClass = EnumEnclosing.InnerNonEnum.class;
        assertNull(ClassUtilities.getClassIfEnum(innerNonEnumClass));

        // A non‑enum static inner class whose enclosing class contains an enum should also return null
        assertNull(ClassUtilities.getClassIfEnum(Outer.Inner.class));
    }
}
