package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.ByteConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;
import java.lang.reflect.Constructor;
import java.lang.reflect.Modifier;

import static org.junit.Assert.*;

public class ByteConversionsTest {

    // Helper to create a dummy Converter – the method under test does not use it.
    private static Converter dummyConverter() {
        return new Converter(new ConverterOptions());
    }

    @Test
    public void testToCharacterWithPositiveByte() {
        Byte b = 65; // ASCII 'A'
        Character result = ByteConversions.toCharacter(b, dummyConverter());
        assertEquals(Character.valueOf('A'), result);
    }

    @Test
    public void testToCharacterWithZeroByte() {
        Byte b = 0;
        Character result = ByteConversions.toCharacter(b, dummyConverter());
        assertEquals(Character.valueOf('\u0000'), result);
    }

    @Test
    public void testToCharacterWithMaxByte() {
        Byte b = Byte.MAX_VALUE; // 127
        Character result = ByteConversions.toCharacter(b, dummyConverter());
        assertEquals(Character.valueOf((char) 127), result);
    }

    @Test
    public void testToCharacterWithMinByte() {
        Byte b = Byte.MIN_VALUE; // -128 -> 0x80
        Character result = ByteConversions.toCharacter(b, dummyConverter());
        assertEquals(Character.valueOf((char) 0x80), result);
    }

    @Test
    public void testToCharacterWithNegativeByte() {
        Byte b = -1; // 0xFF
        Character result = ByteConversions.toCharacter(b, dummyConverter());
        assertEquals(Character.valueOf((char) 0xFF), result);
    }

    @Test
    public void testToCharacterWithNullConverter() {
        Byte b = 100;
        // The converter argument is ignored, so passing null must not cause any problem.
        Character result = ByteConversions.toCharacter(b, null);
        assertEquals(Character.valueOf((char) 100), result);
    }

    @Test(expected = NullPointerException.class)
    public void testToCharacterWithNullFromThrowsNPE() {
        // Casting null to Byte yields null; calling byteValue() triggers NPE.
        ByteConversions.toCharacter(null, dummyConverter());
    }

    @Test(expected = ClassCastException.class)
    public void testToCharacterWithInvalidFromThrowsClassCastException() {
        // Passing an object that is not a Byte should cause a ClassCastException.
        String notAByte = "not a byte";
        ByteConversions.toCharacter(notAByte, dummyConverter());
    }

    @Test
    public void testPrivateConstructorIsInaccessible() throws Exception {
        Constructor<ByteConversions> ctor = ByteConversions.class.getDeclaredConstructor();
        assertTrue("Constructor should be private", Modifier.isPrivate(ctor.getModifiers()));
        // Ensure that even if we make it accessible, we can instantiate (for coverage only)
        ctor.setAccessible(true);
        Object instance = ctor.newInstance();
        assertNotNull(instance);
    }
}
