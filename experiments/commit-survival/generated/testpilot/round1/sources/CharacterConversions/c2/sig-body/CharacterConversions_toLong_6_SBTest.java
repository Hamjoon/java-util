package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CharacterConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;

public class CharacterConversions_toLong_6_SBTest {

    @Test
    public void testToLong() {
        // Normal case: Character object
        long result = CharacterConversions.toLong(Character.valueOf('Z'), null);
        assertEquals((long) 'Z', result);

        // Normal case: primitive char autoboxed to Character
        result = CharacterConversions.toLong('a', null);
        assertEquals((long) 'a', result);

        // Null input should result in NullPointerException (casting null to char)
        try {
            CharacterConversions.toLong(null, null);
            fail("Expected NullPointerException for null input");
        } catch (NullPointerException e) {
            // expected
        }

        // Non‑character input should result in ClassCastException
        try {
            CharacterConversions.toLong(Integer.valueOf(5), null);
            fail("Expected ClassCastException for non‑character input");
        } catch (ClassCastException e) {
            // expected
        }
    }
}
