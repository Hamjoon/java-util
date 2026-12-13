package com.cedarsoftware.util;

import com.cedarsoftware.util.ClassUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class ClassUtilities_getClassIfEnum_16_STest {

    // Sample enum for testing
    private enum SampleEnum {
        ONE, TWO, THREE
    }

    // Non‑enum class for testing
    private static class SampleClass {
    }

    @Test
    public void testGetClassIfEnum() {
        // Enum class should be returned unchanged
        Class<?> enumResult = ClassUtilities.getClassIfEnum(SampleEnum.class);
        assertSame("Enum class should be returned as‑is", SampleEnum.class, enumResult);

        // Non‑enum class should yield null
        Class<?> nonEnumResult = ClassUtilities.getClassIfEnum(SampleClass.class);
        assertNull("Non‑enum class should return null", nonEnumResult);

        // Null argument should also yield null (defensive check)
        Class<?> nullResult = ClassUtilities.getClassIfEnum(null);
        assertNull("Null argument should return null", nullResult);
    }
}
