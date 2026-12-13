package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CharacterArrayConversions;
import org.junit.Test;
import static org.junit.Assert.*;

public class CharacterArrayConversions_toString_1_SBTest {

    @Test
    public void testToString() {
        // Normal case: non‑empty array of characters
        Character[] hello = new Character[] {'H', 'e', 'l', 'l', 'o'};
        String resultHello = CharacterArrayConversions.toString(hello, null);
        assertEquals("Hello", resultHello);

        // Edge case: empty array should produce an empty string
        Character[] empty = new Character[0];
        String resultEmpty = CharacterArrayConversions.toString(empty, null);
        assertEquals("", resultEmpty);

        // Edge case: array containing a null element – StringBuilder appends the literal "null"
        Character[] withNull = new Character[] {'A', null, 'B'};
        String resultWithNull = CharacterArrayConversions.toString(withNull, null);
        assertEquals("AnullB", resultWithNull);
    }
}
