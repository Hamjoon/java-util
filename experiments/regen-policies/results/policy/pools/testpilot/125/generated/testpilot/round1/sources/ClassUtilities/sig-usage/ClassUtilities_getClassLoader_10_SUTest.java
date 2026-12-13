package com.cedarsoftware.util;

import com.cedarsoftware.util.ClassUtilities;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.ExceptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class ClassUtilities_getClassLoader_10_SUTest {

    @Test
    public void testGetClassLoader() {
        // Obtain the ClassLoader from the utility method
        ClassLoader loader = ClassUtilities.getClassLoader();
        assertNotNull("ClassUtilities.getClassLoader() must not return null", loader);

        // Verify that the loader can load this test class itself
        try {
            Class<?> loaded = loader.loadClass(this.getClass().getName());
            assertEquals("The loader should be able to load the test class", this.getClass(), loaded);
        } catch (ClassNotFoundException e) {
            fail("ClassLoader returned by ClassUtilities could not load the test class: " + e);
        }

        // Ensure that repeated calls return the same ClassLoader instance (idempotent)
        ClassLoader secondLoader = ClassUtilities.getClassLoader();
        assertSame("Subsequent calls to getClassLoader() should return the same instance", loader, secondLoader);
    }
}
