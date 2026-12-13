package com.cedarsoftware.util;

import com.cedarsoftware.util.ClassUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class ClassUtilities_getClassIfEnum_16_SBTest {

    // Simple enum with a constant that has a class body to force a synthetic subclass.
    private enum SampleEnum {
        ONE {
            @Override public String toString() { return "ONE"; }
        },
        TWO
    }

    @Test
    public void testGetClassIfEnum() {
        // 1. Null input should return null.
        assertNull("Null argument should return null", ClassUtilities.getClassIfEnum(null));

        // 2. Passing the enum class itself should return the same class.
        Class<?> enumClassResult = ClassUtilities.getClassIfEnum(SampleEnum.class);
        assertNotNull("Result for enum class should not be null", enumClassResult);
        assertEquals("Result for enum class should be the enum class itself",
                SampleEnum.class, enumClassResult);

        // 3. Passing a synthetic subclass (enum constant with a class body) should resolve to the enum class.
        Class<?> constantClass = SampleEnum.ONE.getClass(); // synthetic subclass SampleEnum$1
        Class<?> resolvedClass = ClassUtilities.getClassIfEnum(constantClass);
        assertNotNull("Result for enum constant subclass should not be null", resolvedClass);
        assertEquals("Result for enum constant subclass should resolve to the enum class",
                SampleEnum.class, resolvedClass);

        // 4. Passing a regular enum constant (no class body) should also resolve to the enum class.
        Class<?> regularConstantClass = SampleEnum.TWO.getClass(); // is SampleEnum.class
        Class<?> resolvedRegular = ClassUtilities.getClassIfEnum(regularConstantClass);
        assertNotNull("Result for regular enum constant should not be null", resolvedRegular);
        assertEquals("Result for regular enum constant should be the enum class",
                SampleEnum.class, resolvedRegular);
    }
}
