package com.cedarsoftware.util;

import com.cedarsoftware.util.ClassUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class ClassUtilities_getClassIfEnum_16_SBDTest {

    // Simple enum used for testing
    private enum TestEnum {
        VALUE1, VALUE2
    }

    @Test
    public void testGetClassIfEnum() {
        // Null input should return null
        assertNull("Null argument should return null", ClassUtilities.getClassIfEnum(null));

        // Direct enum class should return itself
        assertEquals("Enum class should be returned for the enum type itself",
                TestEnum.class, ClassUtilities.getClassIfEnum(TestEnum.class));

        // Enum constant's runtime class should also resolve to the enum type
        assertEquals("Enum class should be returned for an enum constant's class",
                TestEnum.class, ClassUtilities.getClassIfEnum(TestEnum.VALUE1.getClass()));

        // Non‑enum class should return null
        assertNull("Non‑enum class should return null", ClassUtilities.getClassIfEnum(String.class));

        // Re‑invoke to ensure caching does not affect correctness
        assertEquals("Repeated call should still return the enum class",
                TestEnum.class, ClassUtilities.getClassIfEnum(TestEnum.class));
    }
}
