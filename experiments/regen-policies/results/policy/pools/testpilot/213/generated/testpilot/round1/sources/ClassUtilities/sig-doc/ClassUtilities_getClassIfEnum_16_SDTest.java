package com.cedarsoftware.util;

import com.cedarsoftware.util.ClassUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class ClassUtilities_getClassIfEnum_16_SDTest {

    // Sample enum for testing
    private enum SampleEnum {
        ONE, TWO
    }

    @Test
    public void testGetClassIfEnum() {
        // When the class itself is an enum, the same class should be returned
        Class<?> enumResult = ClassUtilities.getClassIfEnum(SampleEnum.class);
        assertEquals(SampleEnum.class, enumResult);

        // When a non‑enum class is supplied, the method should return null
        assertNull(ClassUtilities.getClassIfEnum(String.class));

        // When null is supplied, the method should also return null
        assertNull(ClassUtilities.getClassIfEnum(null));
    }
}
