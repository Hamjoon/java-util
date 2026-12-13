package com.cedarsoftware.util;

import com.cedarsoftware.util.ClassUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class ClassUtilities_isClassFinal_7_SBTest {

    // A final class – should be reported as final
    private static final class FinalClass {}

    // A regular (non‑final) class – should be reported as not final
    private static class RegularClass {}

    // An abstract class – also not final
    private static abstract class AbstractClass {}

    // An interface – not final
    private interface InterfaceClass {}

    @Test
    public void testIsClassFinal() {
        // Positive case: final class
        assertTrue("FinalClass should be reported as final",
                ClassUtilities.isClassFinal(FinalClass.class));

        // Negative cases: non‑final, abstract, interface
        assertFalse("RegularClass should not be reported as final",
                ClassUtilities.isClassFinal(RegularClass.class));

        assertFalse("AbstractClass should not be reported as final",
                ClassUtilities.isClassFinal(AbstractClass.class));

        assertFalse("InterfaceClass should not be reported as final",
                ClassUtilities.isClassFinal(InterfaceClass.class));
    }
}
