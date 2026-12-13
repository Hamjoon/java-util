package com.cedarsoftware.util;

import com.cedarsoftware.util.ClassUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link ClassUtilities#getClassLoader()}.
 */
public class ClassUtilities_getClassLoader_10_STest {

    @Test
    public void testGetClassLoader() throws Exception {
        // Obtain the ClassLoader from the utility method.
        ClassLoader loader = ClassUtilities.getClassLoader();

        // The loader must never be null.
        assertNotNull("ClassUtilities.getClassLoader() returned null", loader);

        // It must be able to load a core JDK class.
        Class<?> stringClass = loader.loadClass("java.lang.String");
        assertEquals("Failed to load java.lang.String via the returned ClassLoader",
                     String.class, stringClass);

        // It must be able to load this test class itself.
        Class<?> selfClass = loader.loadClass(this.getClass().getName());
        assertEquals("Returned ClassLoader could not load the test class",
                     this.getClass(), selfClass);

        // If the thread context ClassLoader is set, the utility should return either that
        // or the ClassLoader that loaded ClassUtilities (implementation dependent).
        ClassLoader context = Thread.currentThread().getContextClassLoader();
        if (context != null) {
            assertThat("Returned ClassLoader is not the expected one",
                       loader,
                       Matchers.anyOf(
                               Matchers.is(context),
                               Matchers.is(ClassUtilities.class.getClassLoader())
                       ));
        }
    }
}
