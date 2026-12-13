package com.cedarsoftware.util;

import com.cedarsoftware.util.ClassUtilities;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.ExceptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class ClassUtilities_isClassFinal_6_SBDTest {

    @Test
    public void testIsClassFinal() {
        // Positive cases – known final classes
        assertTrue("String should be reported as final", ClassUtilities.isClassFinal(String.class));
        assertTrue("Integer should be reported as final", ClassUtilities.isClassFinal(Integer.class));

        // Negative case – a standard non‑final class
        assertFalse("ArrayList should not be reported as final", ClassUtilities.isClassFinal(java.util.ArrayList.class));

        // Local classes to verify behaviour on user‑defined types
        class NonFinalLocal {}
        final class FinalLocal {}

        assertFalse("NonFinalLocal should not be reported as final", ClassUtilities.isClassFinal(NonFinalLocal.class));
        assertTrue("FinalLocal should be reported as final", ClassUtilities.isClassFinal(FinalLocal.class));

        // Null argument must cause NullPointerException
        try {
            ClassUtilities.isClassFinal(null);
            fail("Expected NullPointerException when passing null");
        } catch (NullPointerException expected) {
            // Expected exception – test passes
        }
    }
}
