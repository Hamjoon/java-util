package com.cedarsoftware.util;

import com.cedarsoftware.util.ClassUtilities;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import org.mockito.Mockito;
import org.mockito.stubbing.Answer;

import java.util.Arrays;
import java.util.Collection;
import java.util.List;

import static org.junit.Assert.*;

public class ClassUtilities_newInstance_17_SBDTest {

    /** Simple class used for instantiation tests. */
    public static class TestClass {
        private final String text;
        private final int number;

        public TestClass() {
            this.text = "default";
            this.number = -1;
        }

        public TestClass(String text, int number) {
            this.text = text;
            this.number = number;
        }

        public String getText() {
            return text;
        }

        public int getNumber() {
            return number;
        }
    }

    @Test
    public void testNewInstance() {
        // --------------------------------------------------------------------
        // Prepare a Converter mock that supplies sensible defaults for primitive
        // types when a null value is converted. For non‑null source values it
        // simply returns the source value (the behaviour of the real Converter
        // for the cases exercised by this test).
        // --------------------------------------------------------------------
        Converter converter = Mockito.mock(Converter.class);
        Answer<Object> defaultAnswer = invocation -> {
            Object source = invocation.getArgument(0);
            Class<?> target = invocation.getArgument(1);

            // If we have a non‑null source, just return it – this mimics the real
            // Converter's identity conversion for compatible types.
            if (source != null) {
                return source;
            }

            // Source is null – provide a sensible default for primitive targets.
            if (target == int.class || target == Integer.class) return 0;
            if (target == long.class || target == Long.class) return 0L;
            if (target == short.class || target == Short.class) return (short) 0;
            if (target == byte.class || target == Byte.class) return (byte) 0;
            if (target == double.class || target == Double.class) return 0.0;
            if (target == float.class || target == Float.class) return 0.0f;
            if (target == boolean.class || target == Boolean.class) return false;
            if (target == char.class || target == Character.class) return '\0';
            return null; // for non‑primitive types
        };
        Mockito.when(converter.convert(Mockito.any(), Mockito.any())).thenAnswer(defaultAnswer);

        // --------------------------------------------------------------------
        // 1) Instantiate TestClass using a matching argument list.
        // --------------------------------------------------------------------
        List<Object> args = Arrays.asList("hello", 42);
        Object instanceWithArgs = ClassUtilities.newInstance(converter, TestClass.class, args);
        assertTrue("Instance should be of type TestClass", instanceWithArgs instanceof TestClass);
        TestClass tcWithArgs = (TestClass) instanceWithArgs;
        assertEquals("hello", tcWithArgs.getText());
        assertEquals(42, tcWithArgs.getNumber());

        // --------------------------------------------------------------------
        // 2) Instantiate TestClass with a null argument collection – the no‑arg
        //    constructor should be chosen.
        // --------------------------------------------------------------------
        Object instanceNoArgs = ClassUtilities.newInstance(converter, TestClass.class, (Collection<?>) null);
        assertTrue("Instance should be of type TestClass", instanceNoArgs instanceof TestClass);
        TestClass tcNoArgs = (TestClass) instanceNoArgs;
        assertEquals("default", tcNoArgs.getText());
        assertEquals(-1, tcNoArgs.getNumber());
    }
}
