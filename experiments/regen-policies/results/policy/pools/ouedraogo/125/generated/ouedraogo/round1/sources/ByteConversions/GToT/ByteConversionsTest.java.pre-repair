package com.cedarsoftware.util.convert;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class ByteConversionsTest {

    /** Helper to create a dummy Converter – the method under test does not use it. */
    private static Converter dummyConverter() {
        return new Converter(new ConverterOptions());
    }

    /* --------------------------------------------------------------
     *  Basic functionality tests
     * -------------------------------------------------------------- */

    @Test
    public void toCharacter_positiveByte_returnsCorrespondingChar() {
        Byte input = 65;                       // ASCII 'A'
        Character result = ByteConversions.toCharacter(input, dummyConverter());
        assertEquals(Character.valueOf('A'), result);
    }

    @Test
    public void toCharacter_zeroByte_returnsNullChar() {
        Byte input = 0;
        Character result = ByteConversions.toCharacter(input, dummyConverter());
        assertEquals(Character.valueOf('\u0000'), result);
    }

    @Test
    public void toCharacter_maxByte_returnsMaxChar() {
        Byte input = Byte.MAX_VALUE;           // 127
        Character result = ByteConversions.toCharacter(input, dummyConverter());
        assertEquals(Character.valueOf((char)127), result);
    }

    @Test
    public void toCharacter_minByte_returnsUnsignedChar() {
        Byte input = Byte.MIN_VALUE;           // -128
        Character result = ByteConversions.toCharacter(input, dummyConverter());
        // -128 as unsigned 16‑bit = 0xFF80 = 65408
        assertEquals(Character.valueOf((char)0xFF80), result);
    }

    @Test
    public void toCharacter_negativeByte_returnsUnsignedChar() {
        Byte input = -1;                       // 0xFF = 255 as unsigned, char becomes 0xFFFF = 65535
        Character result = ByteConversions.toCharacter(input, dummyConverter());
        assertEquals(Character.valueOf((char)0xFFFF), result);
    }

    @Test
    public void toCharacter_converterCanBeNull() {
        Byte input = 10;
        // The method does not touch the converter, so null is acceptable.
        Character result = ByteConversions.toCharacter(input, null);
        assertEquals(Character.valueOf((char)10), result);
    }

    /* --------------------------------------------------------------
     *  Edge‑case / exception handling tests
     * -------------------------------------------------------------- */

    @Test(expected = NullPointerException.class)
    public void toCharacter_nullFrom_throwsNullPointerException() {
        // Casting null to Byte succeeds (result is null) but the subsequent
        // call to byteValue() triggers NPE.
        ByteConversions.toCharacter(null, dummyConverter());
    }

    @Test(expected = ClassCastException.class)
    public void toCharacter_wrongType_throwsClassCastException() {
        // Passing an object that is not a Byte should cause a ClassCastException
        // when the method attempts the cast.
        ByteConversions.toCharacter("not a byte", dummyConverter());
    }

    @Test
    public void toCharacter_allByteValues_coverFullCharRange() {
        // Verify that each possible byte value maps to the expected char.
        for (int i = Byte.MIN_VALUE; i <= Byte.MAX_VALUE; i++) {
            Byte b = (byte) i;
            Character ch = ByteConversions.toCharacter(b, dummyConverter());
            // Expected char is the unsigned conversion of the byte value.
            char expected = (char) b.byteValue();
            assertThat("Byte value " + i + " should map to char " + (int)expected,
                    ch, is(Character.valueOf(expected)));
        }
    }
}
