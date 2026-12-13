package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.VoidConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;

import static org.junit.Assert.*;

public class VoidConversionsTest {

    // -----------------------------------------------------------------
    // List of public (package‑visible) methods in VoidConversions
    // -----------------------------------------------------------------
    // static Object   toNull(Object from, Converter converter)
    // static Boolean  toBoolean(Object from, Converter converter)
    // static Character toCharacter(Object from, Converter converter)

    // -----------------------------------------------------------------
    // Helper to obtain a simple, valid Converter instance for the tests
    // -----------------------------------------------------------------
    private Converter getDefaultConverter() {
        // Converter requires a ConverterOptions instance; using the default ctor.
        return new Converter(new ConverterOptions());
    }

    // -----------------------------------------------------------------
    // Basic functionality tests
    // -----------------------------------------------------------------
    @Test
    public void testToNullReturnsNull() {
        Converter converter = getDefaultConverter();
        Object result = VoidConversions.toNull("anyString", converter);
        assertNull("toNull should always return null", result);
    }

    @Test
    public void testToBooleanAlwaysFalse() {
        Converter converter = getDefaultConverter();
        Boolean result = VoidConversions.toBoolean("anyString", converter);
        assertNotNull("toBoolean should never return null", result);
        assertSame("toBoolean should always return Boolean.FALSE", Boolean.FALSE, result);
    }

    @Test
    public void testToCharacterAlwaysMinValue() {
        Converter converter = getDefaultConverter();
        Character result = VoidConversions.toCharacter("anyString", converter);
        assertNotNull("toCharacter should never return null", result);
        assertEquals("toCharacter should always return Character.MIN_VALUE",
                Character.valueOf(Character.MIN_VALUE), result);
    }

    // -----------------------------------------------------------------
    // Edge‑case tests – varying the 'from' argument
    // -----------------------------------------------------------------
    @Test
    public void testToNullWithNullFrom() {
        Converter converter = getDefaultConverter();
        assertNull("toNull must return null even when 'from' is null",
                VoidConversions.toNull(null, converter));
    }

    @Test
    public void testToBooleanWithNullFrom() {
        Converter converter = getDefaultConverter();
        assertSame("toBoolean must return Boolean.FALSE even when 'from' is null",
                Boolean.FALSE, VoidConversions.toBoolean(null, converter));
    }

    @Test
    public void testToCharacterWithNullFrom() {
        Converter converter = getDefaultConverter();
        assertEquals("toCharacter must return Character.MIN_VALUE even when 'from' is null",
                Character.valueOf(Character.MIN_VALUE),
                VoidConversions.toCharacter(null, converter));
    }

    // -----------------------------------------------------------------
    // Edge‑case tests – varying the 'converter' argument (including null)
    // -----------------------------------------------------------------
    @Test
    public void testToNullWithNullConverter() {
        // The method does not use the converter, so passing null must not throw.
        assertNull("toNull should return null even when converter is null",
                VoidConversions.toNull("anything", null));
    }

    @Test
    public void testToBooleanWithNullConverter() {
        // The method does not use the converter, so passing null must not throw.
        assertSame("toBoolean should return Boolean.FALSE even when converter is null",
                Boolean.FALSE,
                VoidConversions.toBoolean("anything", null));
    }

    @Test
    public void testToCharacterWithNullConverter() {
        // The method does not use the converter, so passing null must not throw.
        assertEquals("toCharacter should return Character.MIN_VALUE even when converter is null",
                Character.valueOf(Character.MIN_VALUE),
                VoidConversions.toCharacter("anything", null));
    }

    // -----------------------------------------------------------------
    // Additional sanity checks – different object types for 'from'
    // -----------------------------------------------------------------
    @Test
    public void testToBooleanWithVariousFromTypes() {
        Converter converter = getDefaultConverter();

        assertSame(Boolean.FALSE, VoidConversions.toBoolean(123, converter));
        assertSame(Boolean.FALSE, VoidConversions.toBoolean(45.6, converter));
        assertSame(Boolean.FALSE, VoidConversions.toBoolean(new Object(), converter));
        assertSame(Boolean.FALSE, VoidConversions.toBoolean(Boolean.TRUE, converter));
    }

    @Test
    public void testToCharacterWithVariousFromTypes() {
        Converter converter = getDefaultConverter();

        assertEquals(Character.valueOf(Character.MIN_VALUE), VoidConversions.toCharacter(123, converter));
        assertEquals(Character.valueOf(Character.MIN_VALUE), VoidConversions.toCharacter("string", converter));
        assertEquals(Character.valueOf(Character.MIN_VALUE), VoidConversions.toCharacter(new Object(), converter));
    }
}
