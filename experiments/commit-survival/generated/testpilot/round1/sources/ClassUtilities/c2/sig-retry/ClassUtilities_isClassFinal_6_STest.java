package com.cedarsoftware.util;

import com.cedarsoftware.util.ClassUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class ClassUtilities_isClassFinal_6_STest {

    // A final class – should be reported as final
    private static final class FinalClass {}

    // A regular (non‑final) class – should be reported as not final
    private static class NonFinalClass {}

    // An abstract class – also not final
    private static abstract class AbstractClass {}

    // An interface – interfaces are not final
    private interface TestInterface {}

    @Test
    public void testIsClassFinal() {
        // final class
        assertTrue("FinalClass should be reported as final",
                ClassUtilities.isClassFinal(FinalClass.class));

        // non‑final concrete class
        assertFalse("NonFinalClass should not be reported as final",
                ClassUtilities.isClassFinal(NonFinalClass.class));

        // abstract class
        assertFalse("AbstractClass should not be reported as final",
                ClassUtilities.isClassFinal(AbstractClass.class));

        // interface
        assertFalse("TestInterface should not be reported as final",
                ClassUtilities.isClassFinal(TestInterface.class));

        // primitive type (int) – primitives are considered final in Java
        assertTrue("int.class should be reported as final",
                ClassUtilities.isClassFinal(int.class));
    }
}
