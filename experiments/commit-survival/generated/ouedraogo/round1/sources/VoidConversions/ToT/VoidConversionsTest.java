package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.VoidConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;

import java.lang.reflect.Constructor;
import java.lang.reflect.Modifier;

import static org.junit.Assert.*;

public class VoidConversionsTest {

    // ----------------------------------------------------------------------
    // Helper to create a dummy Converter instance (the Converter is not used
    // by the VoidConversions methods, but we need a non‑null instance for the
    // happy‑path tests).
    // ----------------------------------------------------------------------
    private Converter createDummyConverter() {
        return new Converter(new ConverterOptions());
    }

    // ----------------------------------------------------------------------
    // Tests for the private constructor – it must be inaccessible and throw
    // an exception if reflection is used to invoke it.
    // ----------------------------------------------------------------------
    @Test
    public void testPrivateConstructorIsInaccessible() throws Exception {
        Constructor<VoidConversions> ctor = VoidConversions.class.getDeclaredConstructor();
        assertTrue("Constructor should be private", Modifier.isPrivate(ctor.getModifiers()));
        ctor.setAccessible(true);
        try {
            ctor.newInstance();
            fail("Instantiating VoidConversions should throw an exception");
        } catch (Exception e) {
            // The constructor is empty, so the exception will be an
            // InvocationTargetException wrapping an IllegalAccessException or
            // similar. The exact type is not important – we only care that it
            // cannot be instantiated.
            assertNotNull(e);
        }
    }

    // ----------------------------------------------------------------------
    // toNull – typical use case: any input should return null.
    // ----------------------------------------------------------------------
    @Test
    public void testToNullReturnsNullForNonNullInput() {
        Object result = VoidConversions.toNull("any object", createDummyConverter());
        assertNull("toNull must always return null", result);
    }

    @Test
    public void testToNullReturnsNullForNullInput() {
        Object result = VoidConversions.toNull(null, createDummyConverter());
        assertNull("toNull must always return null even when the source is null", result);
    }

    @Test
    public void testToNullReturnsNullWhenConverterIsNull() {
        Object result = VoidConversions.toNull("ignored", null);
        assertNull("toNull must always return null even if the Converter is null", result);
    }

    // ----------------------------------------------------------------------
    // toBoolean – typical use case: always Boolean.FALSE regardless of
    // input or converter.
    // ----------------------------------------------------------------------
    @Test
    public void testToBooleanAlwaysFalseWithString() {
        Boolean result = VoidConversions.toBoolean("true", createDummyConverter());
        assertEquals("toBoolean must always return Boolean.FALSE", Boolean.FALSE, result);
    }

    @Test
    public void testToBooleanAlwaysFalseWithNumber() {
        Boolean result = VoidConversions.toBoolean(123, createDummyConverter());
        assertEquals("toBoolean must always return Boolean.FALSE", Boolean.FALSE, result);
    }

    @Test
    public void testToBooleanAlwaysFalseWithNullInput() {
        Boolean result = VoidConversions.toBoolean(null, createDummyConverter());
        assertEquals("toBoolean must always return Boolean.FALSE even for null input", Boolean.FALSE, result);
    }

    @Test
    public void testToBooleanAlwaysFalseWhenConverterIsNull() {
        Boolean result = VoidConversions.toBoolean("anything", null);
        assertEquals("toBoolean must always return Boolean.FALSE even if the Converter is null", Boolean.FALSE, result);
    }

    // ----------------------------------------------------------------------
    // toCharacter – typical use case: always Character.MIN_VALUE.
    // ----------------------------------------------------------------------
    @Test
    public void testToCharacterAlwaysMinValueWithString() {
        Character result = VoidConversions.toCharacter("abc", createDummyConverter());
        assertEquals("toCharacter must always return Character.MIN_VALUE", Character.MIN_VALUE, (char) result);
    }

    @Test
    public void testToCharacterAlwaysMinValueWithNumber() {
        Character result = VoidConversions.toCharacter(42, createDummyConverter());
        assertEquals("toCharacter must always return Character.MIN_VALUE", Character.MIN_VALUE, (char) result);
    }

    @Test
    public void testToCharacterAlwaysMinValueWithNullInput() {
        Character result = VoidConversions.toCharacter(null, createDummyConverter());
        assertEquals("toCharacter must always return Character.MIN_VALUE even for null input", Character.MIN_VALUE, (char) result);
    }

    @Test
    public void testToCharacterAlwaysMinValueWhenConverterIsNull() {
        Character result = VoidConversions.toCharacter("anything", null);
        assertEquals("toCharacter must always return Character.MIN_VALUE even if the Converter is null", Character.MIN_VALUE, (char) result);
    }
}
