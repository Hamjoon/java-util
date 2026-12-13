package com.cedarsoftware.util;

import com.cedarsoftware.util.ClassUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class ClassUtilities_isClassFinal_6_SBTest {

    // A final class – should be reported as final.
    private static final class FinalClass {}

    // A regular (non‑final) class – should be reported as not final.
    private static class NonFinalClass {}

    // An abstract class – also not final.
    private static abstract class AbstractClass {}

    @Test
    public void testIsClassFinal() {
        // final class
        assertTrue("FinalClass should be reported as final", ClassUtilities.isClassFinal(FinalClass.class));

        // non‑final class
        assertFalse("NonFinalClass should not be reported as final", ClassUtilities.isClassFinal(NonFinalClass.class));

        // abstract class (not final)
        assertFalse("AbstractClass should not be reported as final", ClassUtilities.isClassFinal(AbstractClass.class));

        // a known final JDK class (Integer)
        assertTrue("Integer should be reported as final", ClassUtilities.isClassFinal(Integer.class));

        // null argument – should throw NPE
        try {
            ClassUtilities.isClassFinal(null);
            fail("Calling isClassFinal(null) should throw NullPointerException");
        } catch (NullPointerException expected) {
            // expected path
        }
    }
}
