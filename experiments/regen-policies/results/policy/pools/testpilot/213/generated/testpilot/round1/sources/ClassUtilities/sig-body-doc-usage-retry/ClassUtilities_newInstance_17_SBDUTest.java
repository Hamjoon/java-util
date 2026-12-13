package com.cedarsoftware.util;

import com.cedarsoftware.util.ClassUtilities;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.Assert.*;

public class ClassUtilities_newInstance_17_SBDUTest {

    /** Simple class with a two‑argument constructor used for the happy‑path test. */
    public static class MyClass {
        private final String text;
        private final int number;

        public MyClass(String text, int number) {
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

    /** Class with a single primitive‑int constructor used to verify null‑to‑default conversion. */
    public static class MyClass2 {
        private final int value;

        public MyClass2(int value) {
            this.value = value;
        }

        public int getValue() {
            return value;
        }
    }

    @Test
    public void testNewInstance() {
        // --------------------------------------------------------------------
        // Arrange – a mock Converter that supplies a default int value (0) when
        // a null is supplied for a primitive int parameter (both Integer.class and int.class
        // are used by ClassUtilities during conversion).
        // --------------------------------------------------------------------
        Converter converter = Mockito.mock(Converter.class);
        // When the target type is Integer.class
        Mockito.when(converter.convert(Mockito.isNull(), Mockito.eq(Integer.class)))
               .thenReturn(0);
        // When the target type is the primitive int.class
        Mockito.when(converter.convert(Mockito.isNull(), Mockito.eq(int.class)))
               .thenReturn(0);

        // --------------------------------------------------------------------
        // 1) Normal instantiation with matching arguments.
        // --------------------------------------------------------------------
        List<Object> args = Arrays.asList("hello", 42);
        Object instance = ClassUtilities.newInstance(converter, MyClass.class, args);
        assertNotNull("Instance should not be null", instance);
        assertTrue("Instance should be of type MyClass", instance instanceof MyClass);
        MyClass mc = (MyClass) instance;
        assertEquals("hello", mc.getText());
        assertEquals(42, mc.getNumber());

        // --------------------------------------------------------------------
        // 2) Instantiation where the only argument is null for a primitive int.
        //    The mock Converter should convert the null to 0.
        // --------------------------------------------------------------------
        List<Object> nullArg = Collections.singletonList(null);
        Object instance2 = ClassUtilities.newInstance(converter, MyClass2.class, nullArg);
        assertNotNull("Instance2 should not be null", instance2);
        assertTrue("Instance2 should be of type MyClass2", instance2 instanceof MyClass2);
        MyClass2 mc2 = (MyClass2) instance2;
        assertEquals("Converter should have supplied default 0 for null int", 0, mc2.getValue());
    }
}
