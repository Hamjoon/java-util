package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.StringConversions;
import com.cedarsoftware.util.convert.Options;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.mockito.Mockito.*;

public class StringConversions_toClass_20_SBTest {

    @Test
    public void testToClass() {
        // Arrange – create a mock Converter that returns a mock Options with the current ClassLoader
        Converter converter = mock(Converter.class);
        Options options = mock(Options.class);
        when(converter.getOptions()).thenReturn(options);
        when(options.getClassLoader()).thenReturn(Thread.currentThread().getContextClassLoader());

        // Act – successful conversion of a known class name
        Class<?> clazz = StringConversions.toClass("java.lang.String", converter);

        // Assert – the returned Class should be java.lang.String
        assertEquals(String.class, clazz);

        // Act – attempt conversion of a non‑existent class name
        try {
            StringConversions.toClass("com.this.does.not.Exist", converter);
            fail("Expected IllegalArgumentException for unknown class name");
        } catch (IllegalArgumentException e) {
            // Assert – exception message contains the expected text
            assertThat(e.getMessage(), Matchers.containsString("Cannot convert String"));
        }
    }
}
