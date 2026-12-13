package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.Options;
import org.junit.Test;

import static org.junit.Assert.fail;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import static org.mockito.Mockito.*;

public class StringConversions_toClass_20_SBTest {

    @Test
    public void testToClass() {
        // Arrange – create a mock Converter that returns a mock Options with a known ClassLoader
        Converter converter = mock(Converter.class);
        Options options = mock(Options.class);
        ClassLoader loader = Thread.currentThread().getContextClassLoader();

        when(converter.getOptions()).thenReturn(options);
        when(options.getClassLoader()).thenReturn(loader);

        // Act – successful conversion of a known class name
        Class<?> result = StringConversions.toClass(" java.lang.String ", converter);

        // Assert – the returned Class should be java.lang.String
        assertThat(result, is((Class<?>) String.class));

        // Act & Assert – conversion of an unknown class should throw IllegalArgumentException
        try {
            StringConversions.toClass("com.example.DoesNotExist", converter);
            fail("Expected IllegalArgumentException for unknown class name");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(), containsString("Cannot convert String 'com.example.DoesNotExist' to class"));
        }

        // Verify that the mock interactions occurred as expected
        verify(converter, atLeastOnce()).getOptions();
        verify(options, atLeastOnce()).getClassLoader();
    }
}
