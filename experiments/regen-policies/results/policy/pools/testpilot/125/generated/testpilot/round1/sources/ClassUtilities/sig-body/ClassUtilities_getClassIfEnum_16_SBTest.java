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

        // A non‑enum inner class whose enclosing class is an enum should resolve to that enum
        // (Here we create a class inside an enum to test the enclosing‑class traversal)
        class EnumEnclosing {
            enum InnerEnum { X, Y }
            class InnerNonEnum {}
        }
        // The inner non‑enum class should resolve to its enclosing enum
        Class<?> innerNonEnumClass = EnumEnclosing.InnerNonEnum.class;
        assertEquals(EnumEnclosing.InnerEnum.class,
                ClassUtilities.getClassIfEnum(innerNonEnumClass));

        // A non‑enum static inner class whose enclosing class is a class that itself encloses an enum
        // should resolve to that nested enum via the enclosing‑class chain.
        assertEquals(Outer.NestedEnum.class,
                ClassUtilities.getClassIfEnum(Outer.Inner.class));
    }
}
