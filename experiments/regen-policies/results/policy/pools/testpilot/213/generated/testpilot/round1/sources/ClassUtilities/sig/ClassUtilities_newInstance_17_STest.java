package com.cedarsoftware.util;

// com.cedarsoftware.util.ClassUtilities
// public static Object newInstance(Converter converter, Class<?> c, Collection<?> argumentValues)

import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import java.util.Arrays;
import java.util.Collection;
import java.util.List;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import static org.mockito.Mockito.*;

public class ClassUtilities_newInstance_17_STest {

    /** Simple class with a two‑argument constructor used for the test. */
    public static class TestClass {
        final String text;
        final Integer number;

        public TestClass(String text, Integer number) {
            this.text = text;
            this.number = number;
        }

        public String getText() {
            return text;
        }

        public Integer getNumber() {
            return number;
        }
    }

    @Test
    public void testNewInstance() {
        // Arrange – mock a Converter that will be asked to convert the raw arguments
        Converter converter = mock(Converter.class);
        String rawString = "rawString";
        Integer rawInt = 5;

        // The target types are derived from the constructor of TestClass (String, Integer)
        when(converter.convert(rawString, String.class)).thenReturn("convertedString");
        when(converter.convert(rawInt, Integer.class)).thenReturn(42);

        List<Object> rawArgs = Arrays.asList(rawString, rawInt);

        // Act – invoke the method under test
        Object result = ClassUtilities.newInstance(converter, TestClass.class, rawArgs);

        // Assert – the returned object is a TestClass with the converted values
        assertNotNull("Result should not be null", result);
        assertTrue("Result should be an instance of TestClass", result instanceof TestClass);
        TestClass tc = (TestClass) result;
        assertThat(tc.getText(), is("convertedString"));
        assertThat(tc.getNumber(), is(42));

        // Verify that the converter was called exactly once for each argument with the correct target type
        verify(converter, times(1)).convert(rawString, String.class);
        verify(converter, times(1)).convert(rawInt, Integer.class);
        verifyNoMoreInteractions(converter);
    }
}
