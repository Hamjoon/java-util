package com.cedarsoftware.util;

import com.cedarsoftware.util.ClassUtilities;
import org.junit.Test;
import java.lang.reflect.AccessibleObject;
import java.lang.reflect.Field;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.is;
import org.mockito.Mockito;

/**
 * Tests for {@link ClassUtilities#trySetAccessible(AccessibleObject)}.
 */
public class ClassUtilities_trySetAccessible_18_SBTest {

    // A simple class with a private field used for the reflection test.
    private static class Dummy {
        private int secret = 42;
    }

    @Test
    public void testTrySetAccessible() throws Exception {
        // --------------------------------------------------------------------
        // 1. Normal behaviour – the AccessibleObject should become accessible.
        // --------------------------------------------------------------------
        Field privateField = Dummy.class.getDeclaredField("secret");
        // Ensure the field is not accessible before the call (Java 8 behaviour)
        // In newer JDKs isAccessible() may be true by default; we force it false for the test.
        privateField.setAccessible(false);
        assertThat("pre‑condition: field should not be accessible", privateField.isAccessible(), is(false));

        // Call the method under test.
        ClassUtilities.trySetAccessible(privateField);

        // Verify that the field is now accessible.
        assertThat("field should be made accessible", privateField.isAccessible(), is(true));

        // --------------------------------------------------------------------
        // 2. Exceptional behaviour – setAccessible throws, but the method swallows it.
        // --------------------------------------------------------------------
        AccessibleObject mockAccessible = Mockito.mock(AccessibleObject.class);
        // Simulate a SecurityException (or any RuntimeException) when setAccessible(true) is invoked.
        Mockito.doThrow(new SecurityException("simulated security exception"))
               .when(mockAccessible).setAccessible(true);

        // The call must not propagate the exception.
        try {
            ClassUtilities.trySetAccessible(mockAccessible);
        } catch (Throwable t) {
            fail("trySetAccessible should swallow exceptions, but threw: " + t);
        }

        // Verify that setAccessible(true) was indeed attempted.
        Mockito.verify(mockAccessible).setAccessible(true);
    }
}
