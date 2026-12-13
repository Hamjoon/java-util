package com.cedarsoftware.util;

import com.cedarsoftware.util.ClassUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class ClassUtilities_isClassFinal_6_SBTest {

    // A final class – should be reported as final.
    public static final class FinalClass {}

    // A non‑final class – should be reported as not final.
    public static class NonFinalClass {}

    // An interface – also not final.
    public interface TestInterface {}

    @Test
    public void testIsClassFinal() {
        // Positive case: a known final class.
        assertTrue("java.lang.String is final", ClassUtilities.isClassFinal(String.class));

        // Positive case: our own final class.
        assertTrue("FinalClass should be reported as final", ClassUtilities.isClassFinal(FinalClass.class));

        // Negative cases.
        assertFalse("NonFinalClass should not be reported as final", ClassUtilities.isClassFinal(NonFinalClass.class));
        assertFalse("TestInterface should not be reported as final", ClassUtilities.isClassFinal(TestInterface.class));

        // Array types are considered final by the JVM (they cannot be subclassed),
        // and ClassUtilities reports them as final.
        assertTrue("Array types are reported as final", ClassUtilities.isClassFinal(String[].class));

        // Null argument should throw NullPointerException.
        try {
            ClassUtilities.isClassFinal(null);
            fail("Expected NullPointerException when passing null");
        } catch (NullPointerException expected) {
            // Expected exception – test passes.
        }
    }
}
