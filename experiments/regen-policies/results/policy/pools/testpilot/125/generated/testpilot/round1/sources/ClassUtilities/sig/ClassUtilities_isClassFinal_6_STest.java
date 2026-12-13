package com.cedarsoftware.util;

import com.cedarsoftware.util.ClassUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.ArrayList;
import java.util.List;

/**
 * Tests for {@link ClassUtilities#isClassFinal(Class)}.
 */
public class ClassUtilities_isClassFinal_6_STest {

    @Test
    public void testIsClassFinal() {
        // JDK final class
        assertTrue("String should be reported as final", ClassUtilities.isClassFinal(String.class));

        // JDK non‑final class
        assertFalse("ArrayList should be reported as non‑final", ClassUtilities.isClassFinal(ArrayList.class));

        // Interface (not a class, should be reported as non‑final)
        assertFalse("List (interface) should be reported as non‑final", ClassUtilities.isClassFinal(List.class));

        // Custom final class defined locally
        final class MyFinalClass {}
        assertTrue("MyFinalClass should be reported as final", ClassUtilities.isClassFinal(MyFinalClass.class));

        // Custom non‑final class defined locally
        class MyNonFinalClass {}
        assertFalse("MyNonFinalClass should be reported as non‑final", ClassUtilities.isClassFinal(MyNonFinalClass.class));
    }
}
