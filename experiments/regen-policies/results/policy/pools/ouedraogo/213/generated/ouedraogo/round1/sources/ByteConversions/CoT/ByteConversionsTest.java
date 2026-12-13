package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.ByteConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;
import static org.junit.Assert.*;

public class ByteConversionsTest {

    // -----------------------------------------------------------------
    // Public method signatures extracted from ByteConversions
    // -----------------------------------------------------------------
    // static Character toCharacter(Object from, Converter converter)

    // -----------------------------------------------------------------
    // Basic functionality tests
    // -----------------------------------------------------------------
    @Test
    public void testToCharacter_ValidPositiveByte() {
        Byte input = 65; // ASCII 'A'
        Converter converter = new Converter(new ConverterOptions()); // converter is not used
        Character result = ByteConversions.toCharacter(input, converter);
        assertEquals(Character.valueOf('A'), result);
    }

    @Test
    public void testToCharacter_ZeroByte() {
        Byte input = 0;
        Converter converter = new Converter(new ConverterOptions());
        Character result = ByteConversions.toCharacter(input, converter);
        assertEquals(Character.valueOf('\0'), result);
    }

    @Test
    public void testToCharacter_NegativeByte() {
        Byte input = -1; // 0xFF -> char 0xFFFF (65535)
        Converter converter = new Converter(new ConverterOptions());
        Character result = ByteConversions.toCharacter(input, converter);
        assertEquals(Character.valueOf('\uFFFF'), result);
    }

    @Test
    public void testToCharacter_WithNullConverter() {
        Byte input = 50; // '2'
        // Converter argument is ignored, passing null should not cause NPE
        Character result = ByteConversions.toCharacter(input, null);
        assertEquals(Character.valueOf('2'), result);
    }

    // -----------------------------------------------------------------
    // Edge‑case / exception handling tests
    // -----------------------------------------------------------------
    @Test(expected = NullPointerException.class)
    public void testToCharacter_NullFromObject() {
        // Passing a null reference as the source should trigger NPE when casting to Byte
        ByteConversions.toCharacter(null, new Converter(new ConverterOptions()));
    }

    @Test(expected = ClassCastException.class)
    public void testToCharacter_WrongSourceType() {
        // Passing an object that is not a Byte (e.g., Integer) should cause ClassCastException
        Integer notAByte = 123;
        ByteConversions.toCharacter(notAByte, new Converter(new ConverterOptions()));
    }

    @Test
    public void testToCharacter_ByteObjectIsNull() {
        // Explicitly passing a Byte reference that is null (same as null 'from')
        Byte nullByte = null;
        try {
            ByteConversions.toCharacter(nullByte, new Converter(new ConverterOptions()));
            fail("Expected NullPointerException when the Byte argument is null");
        } catch (NullPointerException expected) {
            // success
        }
    }
}
