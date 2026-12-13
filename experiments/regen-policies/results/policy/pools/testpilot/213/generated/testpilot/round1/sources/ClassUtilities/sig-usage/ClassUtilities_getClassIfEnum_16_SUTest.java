package com.cedarsoftware.util;

import com.cedarsoftware.util.ClassUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class ClassUtilities_getClassIfEnum_16_SUTest {

    // Simple enum for testing – includes a constant with a class body to create an anonymous subclass.
    private enum SampleEnum {
        SIMPLE,
        WITH_BODY {
            @Override public String toString() { return "withBody"; }
        }
    }

    @Test
    public void testGetClassIfEnum() {
        // 1. Passing the enum class itself should return the same class.
        Class<?> resultEnumClass = ClassUtilities.getClassIfEnum(SampleEnum.class);
        assertEquals("When the class itself is an enum, the method should return that class",
                     SampleEnum.class, resultEnumClass);

        // 2. Passing the concrete class of an enum constant that has a class body
        //    (i.e., an anonymous subclass of the enum) should resolve to the enum type.
        Class<?> constantClass = SampleEnum.WITH_BODY.getClass();
        Class<?> resultFromConstant = ClassUtilities.getClassIfEnum(constantClass);
        assertEquals("When the class is a subclass of an enum (constant with body), the method should return the enum class",
                     SampleEnum.class, resultFromConstant);

        // 3. Passing a non‑enum class should yield null.
        Class<?> resultString = ClassUtilities.getClassIfEnum(String.class);
        assertNull("Non‑enum classes should result in null", resultString);
    }
}
