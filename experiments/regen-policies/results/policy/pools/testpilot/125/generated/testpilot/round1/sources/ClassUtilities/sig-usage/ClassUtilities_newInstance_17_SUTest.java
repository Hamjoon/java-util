package com.cedarsoftware.util;

import com.cedarsoftware.util.ClassUtilities;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import java.util.Arrays;
import java.util.Collection;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

/**
 * Tests for {@link ClassUtilities#newInstance(Converter, Class, Collection)}.
 */
public class ClassUtilities_newInstance_17_SUTest {

    /** Simple class used for instantiation tests. */
    public static class SimpleBean {
        private final String name;
        private final int count;

        public SimpleBean(String name, int count) {
            this.name = name;
            this.count = count;
        }

        public String getName() { return name; }
        public int getCount() { return count; }
    }

    @Test
    public void testNewInstance() {
        // ------------------------------------------------------------
        // 1. Happy‑path: create a SimpleBean instance using a mocked Converter
        // ------------------------------------------------------------
        @SuppressWarnings("unchecked")
        Converter mockConverter = mock(Converter.class);

        // The Converter is expected to be called for each argument to convert it
        // to the target constructor parameter type.  For this test we simply
        // return the supplied value unchanged (casting where necessary).
        when(mockConverter.convert(any(), any(Class.class))).thenAnswer(invocation -> {
            Object source = invocation.getArgument(0);
            Class<?> target = invocation.getArgument(1);
            // Primitive wrappers are acceptable as‑is
            if (target.isInstance(source) || (target.isPrimitive() && 
                    ( (target == int.class && source instanceof Number) ||
                      (target == long.class && source instanceof Number) ))) {
                return source;
            }
            // otherwise let the mock return null to surface a failure
            return null;
        });

        Collection<?> args = Arrays.asList("testName", 42);
        Object created = ClassUtilities.newInstance(mockConverter, SimpleBean.class, args);
        assertNotNull("Instance should not be null", created);
        assertTrue("Instance should be of type SimpleBean", created instanceof SimpleBean);
        SimpleBean bean = (SimpleBean) created;
        assertEquals("Name field should be set", "testName", bean.getName());
        assertEquals("Count field should be set", 42, bean.getCount());

        // Verify that the converter was invoked exactly twice (once per argument)
        verify(mockConverter, times(2)).convert(any(), any(Class.class));

        // ------------------------------------------------------------
        // 2. IllegalArgumentException for restricted classes (ProcessBuilder)
        // ------------------------------------------------------------
        try {
            ClassUtilities.newInstance(mockConverter, ProcessBuilder.class, null);
            fail("Expected IllegalArgumentException for ProcessBuilder");
        } catch (IllegalArgumentException e) {
            // expected – message may vary, we only care that the exception type is correct
        }

        // ------------------------------------------------------------
        // 3. IllegalArgumentException for restricted classes (ClassLoader)
        // ------------------------------------------------------------
        try {
            ClassUtilities.newInstance(mockConverter, ClassLoader.class, null);
            fail("Expected IllegalArgumentException for ClassLoader");
        } catch (IllegalArgumentException e) {
            // expected
        }
    }
}
