package com.cedarsoftware.util;

import com.cedarsoftware.util.ClassUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class ClassUtilities_getClassIfEnum_16_SDUTest {

    // Simple enum for testing
    private enum SimpleEnum {
        ONE, TWO;

        // static nested class inside the enum (implicitly static)
        static class Nested { }
    }

    // Regular (non‑enum) class for negative testing
    private static class RegularClass { }

    @Test
    public void testGetClassIfEnum() {
        // 1. Direct enum class should be returned
        assertEquals(SimpleEnum.class, ClassUtilities.getClassIfEnum(SimpleEnum.class));

        // 2. A static nested class inside an enum should resolve to the enclosing enum
        assertEquals(SimpleEnum.class, ClassUtilities.getClassIfEnum(SimpleEnum.Nested.class));

        // 3. A completely unrelated class should yield null
        assertNull(ClassUtilities.getClassIfEnum(RegularClass.class));

        // 4. Passing null should safely return null
        assertNull(ClassUtilities.getClassIfEnum(null));

        // 5. The base java.lang.Enum class itself must be excluded
        assertNull(ClassUtilities.getClassIfEnum(Enum.class));
    }
}
