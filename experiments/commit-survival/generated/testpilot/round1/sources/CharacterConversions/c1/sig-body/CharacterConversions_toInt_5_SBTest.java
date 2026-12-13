package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CharacterConversions;
import org.junit.Test;
import static org.junit.Assert.*;

public class CharacterConversions_toInt_5_SBTest {

    @Test
    public void testToInt() {
        // Normal case: a Character instance
        Character ch = 'Z';
        int result = CharacterConversions.toInt(ch, null);
        assertEquals((int) 'Z', result);

        // Normal case: a primitive char (auto‑boxed to Character)
        int result2 = CharacterConversions.toInt('a', null);
        assertEquals((int) 'a', result2);

        // Edge case: passing an incompatible type should throw ClassCastException
        try {
            CharacterConversions.toInt("B", null);
            fail("Expected ClassCastException when converting a String");
        } catch (ClassCastException expected) {
            // expected exception
        }
    }
}
