package com.cedarsoftware.util;

import com.cedarsoftware.util.ClassUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class ClassUtilities_getClassIfEnum_16_SBUTest {

    // Simple enum for testing
    private enum TestEnum {
        ONE, TWO
    }

    @Test
    public void testGetClassIfEnum() {
        // Null input should return null
        assertNull(ClassUtilities.getClassIfEnum(null));

        // Enum class should return the enum class itself
        assertEquals(TestEnum.class, ClassUtilities.getClassIfEnum(TestEnum.class));

        // Non‑enum class should return null
        assertNull(ClassUtilities.getClassIfEnum(String.class));
    }
}
