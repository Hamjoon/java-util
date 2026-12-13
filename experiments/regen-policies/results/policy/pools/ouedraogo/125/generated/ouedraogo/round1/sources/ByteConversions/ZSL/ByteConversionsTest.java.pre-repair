package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.ByteConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;
import static org.junit.Assert.*;

public class ByteConversionsTest {

    /** Helper to create a minimal, functional Converter instance. */
    private Converter createConverter() {
        // Converter requires a ConverterOptions instance; use the default constructor.
        return new Converter(new ConverterOptions());
    }

    @Test
    public void testPositiveByteConversion() {
        Byte input = 65; // ASCII 'A'
        Converter converter = createConverter();

        Character result = ByteConversions.toCharacter(input, converter);
        assertNotNull("Result should not be null", result);
        assertEquals("Byte 65 should convert to character 'A'", Character.valueOf('A'), result);
    }

    @Test
    public void testZeroByteConversion() {
        Byte input = 0;
        Converter converter = createConverter();

        Character result = ByteConversions.toCharacter(input, converter);
        assertNotNull(result);
        assertEquals(Character.valueOf('\u0000'), result);
    }

    @Test
    public void testNegativeByteConversion() {
        Byte input = -1; // 0xFF when treated as unsigned
        Converter converter = createConverter();

        Character result = ByteConversions.toCharacter(input, converter);
        assertNotNull(result);
        // (char) -1 == 0xFFFF == 65535
        assertEquals(Character.valueOf('\uFFFF'), result);
    }

    @Test
    public void testByteMinValueConversion() {
        Byte input = Byte.MIN_VALUE; // -128
        Converter converter = createConverter();

        Character result = ByteConversions.toCharacter(input, converter);
        assertNotNull(result);
        // (char) -128 == 0xFF80 == 65408
        assertEquals(Character.valueOf('\uFF80'), result);
    }

    @Test
    public void testByteMaxValueConversion() {
        Byte input = Byte.MAX_VALUE; // 127
        Converter converter = createConverter();

        Character result = ByteConversions.toCharacter(input, converter);
        assertNotNull(result);
        assertEquals(Character.valueOf('\u007F'), result);
    }

    @Test
    public void testNullConverterIsIgnored() {
        Byte input = 42;
        // Pass null for the converter; method does not use it.
        Character result = ByteConversions.toCharacter(input, null);
        assertNotNull(result);
        assertEquals(Character.valueOf('*'), result); // 42 -> '*'
    }

    @Test
    public void testNullFromThrowsNullPointerException() {
        Converter converter = createConverter();
        try {
            ByteConversions.toCharacter(null, converter);
            fail("Expected NullPointerException when 'from' is null");
        } catch (NullPointerException expected) {
            // expected path
        }
    }

    @Test
    public void testInvalidFromTypeThrowsClassCastException() {
        Converter converter = createConverter();
        Object notAByte = Integer.valueOf(10);
        try {
            ByteConversions.toCharacter(notAByte, converter);
            fail("Expected ClassCastException when 'from' is not a Byte");
        } catch (ClassCastException expected) {
            // expected path
        }
    }
}
