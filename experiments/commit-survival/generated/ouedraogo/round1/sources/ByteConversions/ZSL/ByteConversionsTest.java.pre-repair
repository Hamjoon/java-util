package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.ByteConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class ByteConversionsTest {

    /** Helper to create a simple Converter instance – the method under test does not use it. */
    private Converter createConverter() {
        return new Converter(new ConverterOptions());
    }

    @Test
    public void toCharacter_WithPositiveByte_ReturnsCorrespondingChar() {
        Byte from = 65; // ASCII 'A'
        Character result = ByteConversions.toCharacter(from, createConverter());

        assertNotNull(result);
        assertEquals(Character.valueOf('A'), result);
    }

    @Test
    public void toCharacter_WithZeroByte_ReturnsNullChar() {
        Byte from = 0;
        Character result = ByteConversions.toCharacter(from, null); // converter is ignored

        assertNotNull(result);
        assertEquals(Character.valueOf('\u0000'), result);
    }

    @Test
    public void toCharacter_WithMaxByte_ReturnsChar127() {
        Byte from = Byte.MAX_VALUE; // 127
        Character result = ByteConversions.toCharacter(from, createConverter());

        assertNotNull(result);
        assertEquals(Character.valueOf((char)127), result);
        assertThat(result.charValue(), is((char)127));
    }

    @Test
    public void toCharacter_WithMinByte_ReturnsCharFF80() {
        Byte from = Byte.MIN_VALUE; // -128
        Character result = ByteConversions.toCharacter(from, createConverter());

        // Expected char value is 0xFF80 (65536 - 128 = 65408)
        char expected = (char) Byte.MIN_VALUE;
        assertNotNull(result);
        assertEquals(Character.valueOf(expected), result);
        assertThat((int) result.charValue(), is((int) expected));
    }

    @Test
    public void toCharacter_WithNegativeByte_ReturnsCharFFFF() {
        Byte from = -1; // 0xFF
        Character result = ByteConversions.toCharacter(from, createConverter());

        // (char)-1 == 0xFFFF == 65535
        char expected = (char) -1;
        assertNotNull(result);
        assertEquals(Character.valueOf(expected), result);
        assertThat((int) result.charValue(), is(65535));
    }

    @Test(expected = NullPointerException.class)
    public void toCharacter_WithNullFrom_ThrowsNullPointerException() {
        ByteConversions.toCharacter(null, createConverter());
    }

    @Test(expected = ClassCastException.class)
    public void toCharacter_WithInvalidSourceType_ThrowsClassCastException() {
        String notAByte = "not a byte";
        ByteConversions.toCharacter(notAByte, createConverter());
    }

    @Test
    public void toCharacter_IgnoresConverterParameter() {
        Byte from = 42;
        // Pass a null converter – the method should still succeed.
        Character result = ByteConversions.toCharacter(from, null);

        assertNotNull(result);
        assertEquals(Character.valueOf((char)42), result);
    }
}
