package com.cedarsoftware.util;

import com.cedarsoftware.util.ClassUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class ClassUtilities_getClassIfEnum_16_SDTest {

    // Sample enum with a nested class
    private enum TestEnum {
        ONE, TWO;
        static class Inner {}
    }

    // Regular (non‑enum) class
    private static class NotEnum {}

    // Outer class that is not an enum, with a nested class
    private static class Outer {
        static class NonEnumInner {}
    }

    @Test
    public void testGetClassIfEnum() {
        // Null input should yield null
        assertNull(ClassUtilities.getClassIfEnum(null));

        // Direct enum class should be returned unchanged
        assertEquals(TestEnum.class, ClassUtilities.getClassIfEnum(TestEnum.class));

        // Enum constant class (java.lang.Enum) must be excluded
        assertNull(ClassUtilities.getClassIfEnum(Enum.class));

        // A class nested inside an enum should resolve to the enclosing enum
        assertEquals(TestEnum.class, ClassUtilities.getClassIfEnum(TestEnum.Inner.class));

        // A regular class that is not an enum should return null
        assertNull(ClassUtilities.getClassIfEnum(NotEnum.class));

        // A class nested inside a non‑enum outer class should also return null
        assertNull(ClassUtilities.getClassIfEnum(Outer.NonEnumInner.class));
    }
}
