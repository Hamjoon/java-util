package com.cedarsoftware.util;

import com.cedarsoftware.util.ClassUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class ClassUtilities_forName_5_STest {

    @Test
    public void testForName() {
        // Arrange: obtain a class loader (use the context class loader)
        ClassLoader loader = Thread.currentThread().getContextClassLoader();

        // Act & Assert: known class should be resolved correctly
        Class<?> stringClass = ClassUtilities.forName("java.lang.String", loader);
        assertNotNull("ClassUtilities.forName should return a non‑null Class for java.lang.String", stringClass);
        assertEquals("Returned class should be java.lang.String", String.class, stringClass);

        // Act & Assert: unknown class should result in null (no exception should be thrown)
        Class<?> missingClass = ClassUtilities.forName("com.this.does.not.Exist", loader);
        assertNull("ClassUtilities.forName should return null for a non‑existent class", missingClass);
    }
}
