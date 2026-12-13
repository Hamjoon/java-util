package com.cedarsoftware.util;

import com.cedarsoftware.util.ClassUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.ArrayList;
import java.util.List;

/**
 * Tests for {@link ClassUtilities#isClassFinal(Class)}.
 */
public class ClassUtilities_isClassFinal_6_SBUTest {

    // a user‑defined final class
    private static final class FinalInner {}

    // a user‑defined non‑final class
    private static class NonFinalInner {}

    @Test
    public void testIsClassFinal() {
        // JDK final classes
        assertTrue("String should be reported as final", ClassUtilities.isClassFinal(String.class));
        assertTrue("Integer should be reported as final", ClassUtilities.isClassFinal(Integer.class));

        // JDK non‑final classes
        assertFalse("ArrayList should not be reported as final", ClassUtilities.isClassFinal(ArrayList.class));
        assertFalse("List (interface) should not be reported as final", ClassUtilities.isClassFinal(List.class));

        // User‑defined classes
        assertTrue("FinalInner should be reported as final", ClassUtilities.isClassFinal(FinalInner.class));
        assertFalse("NonFinalInner should not be reported as final", ClassUtilities.isClassFinal(NonFinalInner.class));
    }
}
