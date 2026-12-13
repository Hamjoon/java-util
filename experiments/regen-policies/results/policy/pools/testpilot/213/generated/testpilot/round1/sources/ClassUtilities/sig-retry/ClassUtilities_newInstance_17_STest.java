package com.cedarsoftware.util;

// com.cedarsoftware.util.ClassUtilities
// public static Object newInstance(Converter converter, Class<?> c, Collection<?> argumentValues)

import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import java.util.Arrays;
import java.util.Collection;
import java.util.List;
import static org.junit.Assert.*;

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
        // Arrange – a (mock) Converter is required by the signature but the current
        // implementation of ClassUtilities.newInstance does not actually use it.
        // Therefore we can safely pass a mock without configuring any behaviour.
        Converter converter = mock(Converter.class);

        // Provide arguments that already match the constructor parameter types.
        List<Object> args = Arrays.asList("convertedString", 42);

        // Act – invoke the method under test.
        Object result = ClassUtilities.newInstance(converter, TestClass.class, args);

        // Assert – the returned object is a TestClass with the supplied values.
        assertNotNull("Result should not be null", result);
        assertTrue("Result should be an instance of TestClass", result instanceof TestClass);
        TestClass tc = (TestClass) result;
        assertEquals("convertedString", tc.getText());
        assertEquals(Integer.valueOf(42), tc.getNumber());

        // No interaction with the converter is expected for the current implementation.
        verifyNoMoreInteractions(converter);
    }
}
