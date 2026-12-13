package com.cedarsoftware.util;

import com.cedarsoftware.util.ClassUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import java.security.AccessControlException;

public class ClassUtilities_forName_5_SBTest {

    @Test
    public void testForName() {
        // 1. Normal class loading – should return the Class object.
        Class<?> stringClass = ClassUtilities.forName("java.lang.String",
                Thread.currentThread().getContextClassLoader());
        assertEquals(String.class, stringClass);

        // 2. Null name – should return null.
        assertNull(ClassUtilities.forName(null, Thread.currentThread().getContextClassLoader()));

        // 3. Empty name – should return null.
        assertNull(ClassUtilities.forName("", Thread.currentThread().getContextClassLoader()));

        // 4. Non‑existent class – should return null (no exception thrown).
        assertNull(ClassUtilities.forName("com.this.does.NotExist",
                Thread.currentThread().getContextClassLoader()));

        // 5. SecurityException from the ClassLoader – should be wrapped in IllegalArgumentException.
        ClassLoader mockLoader = Mockito.mock(ClassLoader.class);
        // Use doThrow to avoid dealing with the checked ClassNotFoundException declared by loadClass.
        Mockito.doThrow(new SecurityException("simulated security failure"))
               .when(mockLoader).loadClass(Mockito.anyString());

        try {
            ClassUtilities.forName("java.lang.String", mockLoader);
            fail("Expected IllegalArgumentException due to SecurityException from ClassLoader");
        } catch (IllegalArgumentException e) {
            // Verify that the cause is the original SecurityException.
            assertTrue(e.getCause() instanceof SecurityException);
            assertThat(e.getMessage(), Matchers.containsString("Security exception"));
        }
    }
}
