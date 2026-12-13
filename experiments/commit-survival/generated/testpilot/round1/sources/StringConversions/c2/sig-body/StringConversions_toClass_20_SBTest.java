package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.ClassUtilities;
import com.cedarsoftware.util.convert.StringConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.Options;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link StringConversions#toClass(Object, Converter)}.
 */
public class StringConversions_toClass_20_SBTest {

    @Test
    public void testToClass() {
        // Arrange – create a mock Converter that returns an Options object whose
        // class loader is the current thread's context class loader.
        Converter converter = Mockito.mock(Converter.class);
        Options options = Mockito.mock(Options.class);
        Mockito.when(converter.getOptions()).thenReturn(options);
        Mockito.when(options.getClassLoader()).thenReturn(Thread.currentThread().getContextClassLoader());

        // Act & Assert – valid class name should be resolved.
        Class<?> result = StringConversions.toClass(" java.lang.String ", converter);
        assertEquals(String.class, result);

        // Act & Assert – invalid class name should throw IllegalArgumentException.
        try {
            StringConversions.toClass("com.this.does.not.Exist", converter);
            fail("Expected IllegalArgumentException for unknown class name");
        } catch (IllegalArgumentException e) {
            // Verify that the exception message contains the original string (trimmed)
            assertTrue(e.getMessage().contains("Cannot convert String 'com.this.does.not.Exist' to class"));
        }
    }
}
