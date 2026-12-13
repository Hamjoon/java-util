package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class ClassUtilities_getClassIfEnum_16_SBDTest {

    // Enum with an inner (non‑static) class
    public enum MyEnum {
        A;
        class Inner {}
    }

    // Regular outer class with an inner class
    public static class RegularOuter {
        class InnerInOuter {}
    }

    @Test
    public void testGetClassIfEnum() {
        // 1. Null input should return null
        assertNull(ClassUtilities.getClassIfEnum(null));

        // 2. Direct enum class should be returned
        assertSame(MyEnum.class, ClassUtilities.getClassIfEnum(MyEnum.class));

        // 3. A non‑enum inner class whose enclosing class is an enum should resolve to that enum
        assertSame(MyEnum.class, ClassUtilities.getClassIfEnum(MyEnum.Inner.class));

        // 4. A non‑enum inner class whose enclosing class is NOT an enum should return null
        assertNull(ClassUtilities.getClassIfEnum(RegularOuter.InnerInOuter.class));

        // 5. java.lang.Enum itself must be excluded
        assertNull(ClassUtilities.getClassIfEnum(Enum.class));
    }
}
