package com.cedarsoftware.util.convert;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class CharacterConversions_toByte_3_STest {

    @Test
    public void testToByte() {
        // Direct conversion of a Character – should return the numeric value of the char as a byte
        char ch = 'A'; // ASCII 65
        byte resultFromChar = CharacterConversions.toByte(ch, null);
        assertEquals((byte) 65, resultFromChar);
        assertThat(resultFromChar, is((byte) 65));
    }
}
