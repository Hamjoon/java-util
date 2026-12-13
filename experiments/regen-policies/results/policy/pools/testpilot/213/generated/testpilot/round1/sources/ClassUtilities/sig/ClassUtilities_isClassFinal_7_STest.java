package com.cedarsoftware.util;

import com.cedarsoftware.util.ClassUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class ClassUtilities_isClassFinal_7_STest {

    // Custom types used for verification
    private static final class FinalClass {}
    private static class NonFinalClass {}

    @Test
    public void testIsClassFinal() {
        // Final class from the JDK
        assertTrue("String should be reported as final",
                ClassUtilities.isClassFinal(String.class));

        // Non‑final class from the JDK
        assertFalse("ArrayList should be reported as non‑final",
                ClassUtilities.isClassFinal(java.util.ArrayList.class));

        // Custom final class
        assertTrue("FinalClass should be reported as final",
                ClassUtilities.isClassFinal(FinalClass.class));

        // Custom non‑final class
        assertFalse("NonFinalClass should be reported as non‑final",
                ClassUtilities.isClassFinal(NonFinalClass.class));

        // Primitive type – primitives are inherently final
        assertTrue("int primitive class should be reported as final",
                ClassUtilities.isClassFinal(int.class));
    }
}
