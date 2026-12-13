package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.StringBuilderConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;

import java.lang.reflect.Constructor;
import java.lang.reflect.Modifier;

import static org.junit.Assert.*;

public class StringBuilderConversionsTest {

    /** Simple POJO used to verify that the object's own toString() is returned. */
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

    /** A class whose toString() deliberately throws an exception – used to confirm exception propagation. */
    private static final class Exploding {
        @Override
        public String toString() {
            throw new IllegalStateException("boom");
        }
    }

    /** Helper to create a real Converter instance (the Converter is not used by the method under test). */
    private static Converter createRealConverter() {
        // ConverterOptions has a public no‑arg constructor according to the supplied API.
        ConverterOptions options = new ConverterOptions();
        return new Converter(options);
    }

    @Test
    public void toString_returnsObjectToString_forString() {
        Converter converter = createRealConverter();
        String input = "hello world";
        String result = StringBuilderConversions.toString(input, converter);
        assertEquals("The method must return the original string's toString()", input, result);
    }

    @Test
    public void toString_returnsObjectToString_forCustomObject() {
        Converter converter = createRealConverter();
        Dummy dummy = new Dummy("xyz");
        String result = StringBuilderConversions.toString(dummy, converter);
        assertEquals("Dummy:xyz", result);
    }

    @Test
    public void toString_ignoresConverter_instance() {
        // Build a Converter that we know works – the method should ignore it completely.
        Converter converter = createRealConverter();
        String input = "ignore me";
        String result = StringBuilderConversions.toString(input, converter);
        assertEquals(input, result);
    }

    @Test
    public void toString_allowsNullConverter() {
        // The implementation does not touch the converter argument, so null is acceptable.
        String input = "null converter test";
        String result = StringBuilderConversions.toString(input, null);
        assertEquals(input, result);
    }

    @Test(expected = NullPointerException.class)
    public void toString_throwsNPE_whenFromIsNull() {
        Converter converter = createRealConverter();
        // This must throw NPE because the method calls from.toString()
        StringBuilderConversions.toString(null, converter);
    }

    @Test
    public void toString_propagatesExceptionFromObjectToString() {
        Converter converter = createRealConverter();
        Exploding exploding = new Exploding();
        try {
            StringBuilderConversions.toString(exploding, converter);
            fail("Expected IllegalStateException to be propagated");
        } catch (IllegalStateException e) {
            assertEquals("boom", e.getMessage());
        }
    }

    @Test
    public void privateConstructor_isNotInstantiable() throws Exception {
        Constructor<StringBuilderConversions> ctor = StringBuilderConversions.class.getDeclaredConstructor();
        // Verify the constructor is private
        assertTrue("Constructor should be private", Modifier.isPrivate(ctor.getModifiers()));

        // Attempting to instantiate without breaking encapsulation should fail
        try {
            ctor.newInstance();
            fail("Expected IllegalAccessException when invoking private constructor");
        } catch (IllegalAccessException expected) {
            // expected path
        }

        // If we forcibly make it accessible, we should be able to instantiate (even though it's useless)
        ctor.setAccessible(true);
        Object instance = ctor.newInstance();
        assertNotNull("Instance created via reflection should not be null", instance);
        assertTrue(instance instanceof StringBuilderConversions);
    }
}
