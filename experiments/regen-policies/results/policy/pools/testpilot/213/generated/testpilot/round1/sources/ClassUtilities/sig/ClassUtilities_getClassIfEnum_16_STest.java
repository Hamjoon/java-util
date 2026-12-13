package com.cedarsoftware.util;

import com.cedarsoftware.util.ClassUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class ClassUtilities_getClassIfEnum_16_STest {

    // Sample enum for testing
    private enum SampleEnum {
        ONE, TWO
    }

    // Sample non‑enum class for testing
    private static class SampleClass {
    }

    @Test
    public void testGetClassIfEnum() {
        // When the class is an enum, the same class should be returned
        Class<?> enumResult = ClassUtilities.getClassIfEnum(SampleEnum.class);
        assertEquals("Enum class should be returned unchanged", SampleEnum.class, enumResult);

        // When the class is not an enum, null should be returned
        assertNull("Non‑enum class should yield null", ClassUtilities.getClassIfEnum(SampleClass.class));

        // When the argument is null, the method should also return null
        assertNull("Null argument should yield null", ClassUtilities.getClassIfEnum(null));
    }
}
