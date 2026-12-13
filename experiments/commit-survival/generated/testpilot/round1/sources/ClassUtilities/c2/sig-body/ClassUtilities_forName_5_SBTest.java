package com.cedarsoftware.util;

import com.cedarsoftware.util.ClassUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests for {@link ClassUtilities#forName(String, ClassLoader)}.
 */
public class ClassUtilities_forName_5_SBTest {

    /**
     * Verifies the contract of {@code ClassUtilities.forName}:
     * <ul>
     *   <li>Returns the correct {@code Class} for a valid class name.</li>
     *   <li>Returns {@code null} for {@code null}, empty, or non‑existent class names.</li>
     *   <li>Wraps a {@code SecurityException} in an {@code IllegalArgumentException}.</li>
     * </ul>
     */
    @Test
    public void testForName() {
        // 1. Valid class name – should return the Class object.
        Class<?> stringClass = ClassUtilities.forName("java.lang.String", Thread.currentThread().getContextClassLoader());
        assertNotNull("Expected non‑null Class for java.lang.String", stringClass);
        assertEquals("Expected java.lang.String class", String.class, stringClass);

        // 2. Null name – should return null.
        assertNull("Expected null when name is null", ClassUtilities.forName(null, Thread.currentThread().getContextClassLoader()));

        // 3. Empty name – should return null.
        assertNull("Expected null when name is empty", ClassUtilities.forName("", Thread.currentThread().getContextClassLoader()));

        // 4. Non‑existent class – should return null.
        assertNull("Expected null for a non‑existent class name",
                ClassUtilities.forName("com.cedarsoftware.util.DoesNotExist", Thread.currentThread().getContextClassLoader()));

        // 5. SecurityException from the ClassLoader – should be wrapped in IllegalArgumentException.
        class ThrowingClassLoader extends ClassLoader {
            @Override
            public Class<?> loadClass(String name) throws ClassNotFoundException {
                throw new SecurityException("simulated security exception");
            }
        }

        try {
            ClassUtilities.forName("java.lang.String", new ThrowingClassLoader());
            fail("Expected IllegalArgumentException due to SecurityException from ClassLoader");
        } catch (IllegalArgumentException e) {
            // Verify that the cause is the original SecurityException.
            assertThat(e.getCause(), Matchers.instanceOf(SecurityException.class));
            assertEquals("Security exception, classForName() call on: java.lang.String", e.getMessage());
        }
    }
}
