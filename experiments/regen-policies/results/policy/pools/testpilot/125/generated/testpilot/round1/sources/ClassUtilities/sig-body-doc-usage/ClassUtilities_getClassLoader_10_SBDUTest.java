package com.cedarsoftware.util;

import com.cedarsoftware.util.ClassUtilities;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.ExceptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests for {@link ClassUtilities#getClassLoader()}.
 */
public class ClassUtilities_getClassLoader_10_SBDUTest {

    @Test
    public void testGetClassLoader() {
        // Act: obtain the ClassLoader via the utility method
        ClassLoader loader = ClassUtilities.getClassLoader();

        // Assert: the loader must not be null
        assertNotNull("ClassUtilities.getClassLoader() returned null", loader);

        // Assert: it should be the same ClassLoader that loaded ClassUtilities itself
        ClassLoader expected = ClassUtilities.class.getClassLoader();
        assertSame("Returned ClassLoader is not the one that loaded ClassUtilities", expected, loader);
    }
}
