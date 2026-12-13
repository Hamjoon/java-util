package com.cedarsoftware.util;

import com.cedarsoftware.util.ClassUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class ClassUtilities_getClassIfEnum_16_SBUTest {

    // Simple enum for direct enum test
    private enum SimpleEnum {
        ONE, TWO
    }

    // Regular (non‑enum) class
    private static class RegularClass {
    }

    // Enum that contains a static inner class
    private enum OuterEnum {
        ; // no constants needed for the test

        static class InnerClass {
        }
    }

    @Test
    public void testGetClassIfEnum() {
        // 1. Null input should return null
        assertNull("Null argument should return null", ClassUtilities.getClassIfEnum(null));

        // 2. Direct enum class should be returned unchanged
        Class<?> resultSimpleEnum = ClassUtilities.getClassIfEnum(SimpleEnum.class);
        assertSame("Direct enum should be returned as‑is", SimpleEnum.class, resultSimpleEnum);

        // 3. A regular (non‑enum) class should yield null
        assertNull("Non‑enum class should return null",
                ClassUtilities.getClassIfEnum(RegularClass.class));

        // 4. An inner class declared inside an enum should resolve to the enclosing enum
        Class<?> resultInner = ClassUtilities.getClassIfEnum(OuterEnum.InnerClass.class);
        assertSame("Inner class of an enum should resolve to the enum",
                OuterEnum.class, resultInner);
    }
}
