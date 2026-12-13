package com.cedarsoftware.util;

import com.cedarsoftware.util.ClassUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class ClassUtilities_isClassFinal_6_SBTest {

    // A simple final class
    private static final class FinalClass {}

    // A simple non‑final class
    private static class NonFinalClass {}

    // An enum (implicitly final)
    private enum MyEnum { A, B }

    @Test
    public void testIsClassFinal() {
        // final class should be reported as final
        assertTrue("FinalClass should be final", ClassUtilities.isClassFinal(FinalClass.class));

        // non‑final class should not be reported as final
        assertFalse("NonFinalClass should not be final", ClassUtilities.isClassFinal(NonFinalClass.class));

        // enum types are implicitly final
        assertTrue("MyEnum should be final (enums are implicitly final)", ClassUtilities.isClassFinal(MyEnum.class));

        // primitive types are treated as final by ClassUtilities
        assertTrue("int primitive type should be considered final", ClassUtilities.isClassFinal(int.class));
    }
}
