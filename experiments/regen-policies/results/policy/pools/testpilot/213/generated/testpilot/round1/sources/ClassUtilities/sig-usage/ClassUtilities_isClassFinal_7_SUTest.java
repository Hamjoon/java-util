package com.cedarsoftware.util;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import com.cedarsoftware.util.ClassUtilities;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.ExceptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import java.util.ArrayList;

public class ClassUtilities_isClassFinal_7_SUTest {

    @Test
    public void testIsClassFinal() {
        // Known final class from the JDK
        assertTrue("String should be reported as final", ClassUtilities.isClassFinal(String.class));

        // Known non‑final class from the JDK
        assertFalse("ArrayList should be reported as non‑final", ClassUtilities.isClassFinal(ArrayList.class));

        // Custom final class defined as a nested static type
        assertTrue("MyFinalClass should be reported as final",
                ClassUtilities.isClassFinal(ClassUtilities_isClassFinal_7_SUTest.MyFinalClass.class));

        // Custom non‑final class defined as a nested static type
        assertFalse("MyNonFinalClass should be reported as non‑final",
                ClassUtilities.isClassFinal(ClassUtilities_isClassFinal_7_SUTest.MyNonFinalClass.class));
    }

    // Nested test types
    public static final class MyFinalClass {}
    public static class MyNonFinalClass {}
}
