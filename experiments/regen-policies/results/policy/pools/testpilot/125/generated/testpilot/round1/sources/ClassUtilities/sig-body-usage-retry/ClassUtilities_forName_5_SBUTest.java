package com.cedarsoftware.util;

import com.cedarsoftware.util.ClassUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.ArrayList;

/**
 * Tests for {@link ClassUtilities#forName(String, ClassLoader)}.
 */
public class ClassUtilities_forName_5_SBUTest {

    @Test
    public void testForName() throws Exception {
        // 1. Null name should return null
        assertNull("null name must return null", ClassUtilities.forName(null, getClass().getClassLoader()));

        // 2. Empty name should return null
        assertNull("empty name must return null", ClassUtilities.forName("", getClass().getClassLoader()));

        // 3. Valid class name should resolve correctly
        Class<?> arrayListClass = ClassUtilities.forName("java.util.ArrayList", getClass().getClassLoader());
        assertNotNull("ArrayList class should be found", arrayListClass);
        assertEquals("Resolved class must be java.util.ArrayList", ArrayList.class, arrayListClass);

        // 4. Non‑existent class name should return null (no exception)
        assertNull("non‑existent class must return null",
                ClassUtilities.forName("com.cedarsoftware.util.DoesNotExist", getClass().getClassLoader()));

        // 5. ClassLoader that throws SecurityException should cause IllegalArgumentException
        ClassLoader securityThrowingLoader = Mockito.mock(ClassLoader.class);
        Mockito.when(securityThrowingLoader.loadClass(Mockito.anyString()))
               .thenThrow(new SecurityException("simulated security exception"));

        try {
            ClassUtilities.forName("java.util.HashMap", securityThrowingLoader);
            fail("Expected IllegalArgumentException due to SecurityException from ClassLoader");
        } catch (IllegalArgumentException e) {
            // Verify that the cause is a SecurityException and the message contains the class name
            assertThat(e.getCause(), Matchers.instanceOf(SecurityException.class));
            assertThat(e.getMessage(), Matchers.containsString("java.util.HashMap"));
        }
    }
}
