package com.cedarsoftware.util;

import com.cedarsoftware.util.ClassUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class ClassUtilities_getClassLoader_10_STest {

    @Test
    public void testGetClassLoader() throws Exception {
        // Obtain the ClassLoader from the utility method
        ClassLoader cl = ClassUtilities.getClassLoader();
        assertNotNull("ClassUtilities.getClassLoader() returned null", cl);

        // The returned ClassLoader should be able to load this test class itself
        Class<?> loaded = cl.loadClass(this.getClass().getName());
        assertEquals("Loaded class should be identical to the test class", this.getClass(), loaded);

        // It should be either the thread‑context ClassLoader or the ClassLoader that defined ClassUtilities
        ClassLoader context = Thread.currentThread().getContextClassLoader();
        ClassLoader utilitiesLoader = ClassUtilities.class.getClassLoader();
        boolean isExpected = cl == context || cl == utilitiesLoader;
        assertTrue("ClassLoader should be the thread‑context loader or the ClassUtilities loader", isExpected);
    }
}
