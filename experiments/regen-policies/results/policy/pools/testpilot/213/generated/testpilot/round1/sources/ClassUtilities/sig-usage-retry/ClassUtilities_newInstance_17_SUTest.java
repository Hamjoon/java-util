package com.cedarsoftware.util;

import com.cedarsoftware.util.ClassUtilities;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.Assert.*;

public class ClassUtilities_newInstance_17_SUTest {

    /**
     * Verify that {@link ClassUtilities#newInstance(Converter, Class, java.util.Collection)}
     * correctly selects a matching constructor and uses the supplied {@link Converter}
     * to convert argument values to the required parameter types.
     */
    @Test
    public void testNewInstance() {
        // --------------------------------------------------------------------
        // Arrange – a mock Converter that can turn a String into an Integer,
        // an int primitive, and passes through Strings unchanged.
        // --------------------------------------------------------------------
        @SuppressWarnings("unchecked")
        Converter converter = Mockito.mock(Converter.class);

        // conversion of a numeric string to Integer
        Mockito.when(converter.convert(Mockito.eq("42"), Mockito.eq(Integer.class)))
               .thenReturn(42);

        // conversion of a numeric string to primitive int (required for the (String,int) ctor)
        Mockito.when(converter.convert(Mockito.eq("42"), Mockito.eq(int.class)))
               .thenReturn(42);

        // conversion of any String to String (identity)
        Mockito.when(converter.convert(Mockito.anyString(), Mockito.eq(String.class)))
               .thenAnswer(invocation -> invocation.getArgument(0));

        // --------------------------------------------------------------------
        // Act – create an instance using the (String, int) constructor.
        // --------------------------------------------------------------------
        List<Object> argsForStringInt = Arrays.asList("hello", "42");
        Object result1 = ClassUtilities.newInstance(converter, MyClass.class, argsForStringInt);

        // --------------------------------------------------------------------
        // Assert – the instance is of the expected type and fields are set.
        // --------------------------------------------------------------------
        assertTrue("Result should be an instance of MyClass", result1 instanceof MyClass);
        MyClass instance1 = (MyClass) result1;
        assertEquals("hello", instance1.getS());
        assertEquals(42, instance1.getI());

        // --------------------------------------------------------------------
        // Act – create an instance using the (Number) constructor.
        // --------------------------------------------------------------------
        List<Object> argsForNumber = Collections.singletonList(7);
        Object result2 = ClassUtilities.newInstance(converter, MyClass.class, argsForNumber);

        // --------------------------------------------------------------------
        // Assert – the Number‑based constructor is chosen.
        // --------------------------------------------------------------------
        assertTrue("Result should be an instance of MyClass", result2 instanceof MyClass);
        MyClass instance2 = (MyClass) result2;
        assertEquals("num", instance2.getS());
        assertEquals(7, instance2.getI());
    }

    // ------------------------------------------------------------------------
    // Helper class used for the test – two distinct constructors.
    // ------------------------------------------------------------------------
    public static class MyClass {
        private final String s;
        private final int i;

        public MyClass(String s, int i) {
            this.s = s;
            this.i = i;
        }

        public MyClass(Number n) {
            this.s = "num";
            this.i = n.intValue();
        }

        public String getS() {
            return s;
        }

        public int getI() {
            return i;
        }
    }
}
