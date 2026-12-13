package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.StringBufferConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;

import java.lang.reflect.Constructor;
import java.lang.reflect.Modifier;

import static org.junit.Assert.*;

public class StringBufferConversionsTest {

    /** Simple dummy class with a predictable toString implementation. */
    private static final class Dummy {
        private final String value;

        Dummy(String value) {
            this.value = value;
        }

        @Override
        public String toString() {
            return "Dummy:" + value;
        }
    }

    /** Dummy class whose toString deliberately returns null. */
    private static final class NullToString {
        @Override
        public String toString() {
            return null;
        }
    }

    /** Helper to obtain a minimal, usable Converter instance. */
    private static Converter createDefaultConverter() {
        // Converter has a public constructor that accepts ConverterOptions.
        // Using the default (no‑arg) constructor of ConverterOptions is sufficient.
        return new Converter(new ConverterOptions());
    }

    @Test
    public void testToStringWithPlainString() {
        String input = "hello world";
        Converter converter = createDefaultConverter();

        String result = StringBufferConversions.toString(input, converter);
        assertEquals("The method should return the original String's toString()", input, result);
    }

    @Test
    public void testToStringWithCustomObject() {
        Dummy dummy = new Dummy("xyz");
        Converter converter = createDefaultConverter();

        String result = StringBufferConversions.toString(dummy, converter);
        assertEquals("The method should delegate to the object's toString()", dummy.toString(), result);
    }

    @Test
    public void testToStringIgnoresConverterArgument() {
        Dummy dummy = new Dummy("ignore");
        // Pass a null converter – the method does not use it, so no NPE should be thrown.
        String result = StringBufferConversions.toString(dummy, null);
        assertEquals("Converter argument is ignored; result must still be object's toString()", dummy.toString(), result);
    }

    @Test
    public void testToStringWhenObjectToStringReturnsNull() {
        NullToString obj = new NullToString();
        Converter converter = createDefaultConverter();

        String result = StringBufferConversions.toString(obj, converter);
        assertNull("If the object's toString returns null, the method should return null", result);
    }

    @Test(expected = NullPointerException.class)
    public void testToStringWithNullObjectThrowsNPE() {
        Converter converter = createDefaultConverter();
        // This should throw NullPointerException because the implementation calls from.toString()
        StringBufferConversions.toString(null, converter);
    }

    @Test
    public void testUtilityClassHasPrivateConstructor() throws Exception {
        Constructor<StringBufferConversions> ctor = StringBufferConversions.class.getDeclaredConstructor();
        assertTrue("Constructor must be private", Modifier.isPrivate(ctor.getModifiers()));

        // Ensure the constructor cannot be invoked without breaking encapsulation
        ctor.setAccessible(true);
        try {
            ctor.newInstance();
            fail("Instantiating the utility class should throw an exception");
        } catch (Exception ex) {
            // The expected outcome is an IllegalAccessException or an InvocationTargetException
            // caused by the private constructor throwing an AssertionError (if any).
            // The exact exception type is not important; we just verify that instantiation fails.
            assertTrue("Expected an exception caused by private constructor", true);
        }
    }
}
