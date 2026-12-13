package com.cedarsoftware.util;

import com.cedarsoftware.util.ClassUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link ClassUtilities#forName(String, ClassLoader)}.
 */
public class ClassUtilities_forName_5_STest {

    @Test
    public void testForName() {
        // Arrange
        ClassLoader loader = Thread.currentThread().getContextClassLoader();

        // Act & Assert – a known class should be resolved correctly
        Class<?> stringClass = ClassUtilities.forName("java.lang.String", loader);
        assertNotNull("Expected java.lang.String to be resolved", stringClass);
        assertEquals("Resolved class should be java.lang.String", String.class, stringClass);

        // Act & Assert – an unknown class should result in null (per ClassUtilities contract)
        Class<?> missingClass = ClassUtilities.forName("com.this.does.not.Exist", loader);
        assertNull("Expected unknown class name to return null", missingClass);
    }
}
