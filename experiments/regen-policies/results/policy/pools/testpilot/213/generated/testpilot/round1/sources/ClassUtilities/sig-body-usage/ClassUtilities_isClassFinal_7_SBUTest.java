package com.cedarsoftware.util;

import com.cedarsoftware.util.ClassUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class ClassUtilities_isClassFinal_7_SBUTest {

    // a user‑defined final class
    private static final class MyFinalClass {}

    // a user‑defined non‑final class
    private static class MyClass {}

    @Test
    public void testIsClassFinal() {
        // JDK final classes
        assertTrue("String should be reported as final", ClassUtilities.isClassFinal(String.class));
        assertTrue("Integer should be reported as final", ClassUtilities.isClassFinal(Integer.class));

        // User‑defined final class
        assertTrue("MyFinalClass should be reported as final", ClassUtilities.isClassFinal(MyFinalClass.class));

        // Non‑final classes
        assertFalse("ArrayList should not be reported as final", ClassUtilities.isClassFinal(java.util.ArrayList.class));
        assertFalse("MyClass should not be reported as final", ClassUtilities.isClassFinal(MyClass.class));

        // Null handling – the method is expected to throw NPE for null input
        try {
            ClassUtilities.isClassFinal(null);
            fail("Calling isClassFinal(null) should throw NullPointerException");
        } catch (NullPointerException expected) {
            // expected path
        }
    }
}
