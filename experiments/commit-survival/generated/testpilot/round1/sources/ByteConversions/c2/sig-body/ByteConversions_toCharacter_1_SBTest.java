package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.ByteConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests for {@link ByteConversions#toCharacter(Object, Converter)}.
 */
public class ByteConversions_toCharacter_1_SBTest {

    @Test
    public void testToCharacter() {
        // Arrange
        Converter mockConverter = Mockito.mock(Converter.class);

        // Positive value (ASCII 'A' == 65)
        Byte posByte = (byte) 65;
        Character posResult = ByteConversions.toCharacter(posByte, mockConverter);
        assertEquals(Character.valueOf('A'), posResult);

        // Zero value
        Byte zeroByte = (byte) 0;
        Character zeroResult = ByteConversions.toCharacter(zeroByte, mockConverter);
        assertEquals(Character.valueOf((char) 0), zeroResult);

        // Negative value (byte -1 should become char 0xFFFF)
        Byte negByte = (byte) -1;
        Character negResult = ByteConversions.toCharacter(negByte, mockConverter);
        assertEquals(Character.valueOf((char) -1), negResult);

        // Verify that the converter argument is ignored (no interactions)
        Mockito.verifyZeroInteractions(mockConverter);

        // Verify that a non‑Byte argument throws ClassCastException
        try {
            ByteConversions.toCharacter("not a byte", mockConverter);
            fail("Expected ClassCastException when passing a non‑Byte object");
        } catch (ClassCastException expected) {
            // expected exception
        }
    }
}
