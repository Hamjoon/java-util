package com.cedarsoftware.util;

import com.cedarsoftware.util.ClassUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class ClassUtilities_getClassIfEnum_16_SDUTest {

    // Sample enum for testing
    private enum SampleEnum {
        ONE, TWO
    }

    // Regular class (non‑enum) for testing
    private static class RegularClass { }

    @Test
    public void testGetClassIfEnum() {
        // null input should yield null
        assertNull(ClassUtilities.getClassIfEnum(null));

        // Direct enum class should be returned unchanged
        assertEquals(SampleEnum.class, ClassUtilities.getClassIfEnum(SampleEnum.class));

        // Enum constant's runtime class is a synthetic subclass; should resolve to the enum type
        Class<?> constantClass = SampleEnum.ONE.getClass();
        assertEquals(SampleEnum.class, ClassUtilities.getClassIfEnum(constantClass));

        // Non‑enum class should return null
        assertNull(ClassUtilities.getClassIfEnum(String.class));
        assertNull(ClassUtilities.getClassIfEnum(RegularClass.class));
    }
}
