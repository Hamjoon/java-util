package com.cedarsoftware.util;

import com.cedarsoftware.util.ClassUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class ClassUtilities_getClassIfEnum_16_SBDUTest {

    // Simple enum without constant‑specific class bodies
    private enum SimpleEnum {
        ONE, TWO
    }

    // Enum with a constant‑specific class body to create a subclass of the enum type
    private enum ComplexEnum {
        A,
        B {
            @Override public String toString() { return "B-special"; }
        },
        C
    }

    // A regular (non‑enum) class for negative testing
    private static class RegularClass { }

    @Test
    public void testGetClassIfEnum() {
        // Null input should yield null
        assertNull("Null argument should return null", ClassUtilities.getClassIfEnum(null));

        // Direct enum class should return itself
        assertSame("Enum class should be returned unchanged",
                SimpleEnum.class,
                ClassUtilities.getClassIfEnum(SimpleEnum.class));

        // Regular class should return null
        assertNull("Non‑enum class should return null",
                ClassUtilities.getClassIfEnum(RegularClass.class));

        // Enum constant class (subclass created by constant‑specific body) should map back to the enum type
        Class<?> complexEnumConstantClass = ComplexEnum.B.getClass();
        assertNotEquals("Constant‑specific class should not be the enum class itself",
                ComplexEnum.class, complexEnumConstantClass);
        assertSame("Subclass of enum should resolve to the original enum class",
                ComplexEnum.class,
                ClassUtilities.getClassIfEnum(complexEnumConstantClass));

        // Normal enum constant (no subclass) should also resolve to the enum class
        assertSame("Enum constant class should resolve to the enum class",
                SimpleEnum.class,
                ClassUtilities.getClassIfEnum(SimpleEnum.ONE.getClass()));
    }
}
