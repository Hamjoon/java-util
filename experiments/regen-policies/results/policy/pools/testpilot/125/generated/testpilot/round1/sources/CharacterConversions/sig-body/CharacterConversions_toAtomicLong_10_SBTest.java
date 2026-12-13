package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CharacterConversions;
import com.cedarsoftware.util.convert.Converter;
import java.util.concurrent.atomic.AtomicLong;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class CharacterConversions_toAtomicLong_10_SBTest {

    @Test
    public void testToAtomicLong() {
        // ----- happy path: a Character instance -----
        Character ch = 'Z';
        AtomicLong atomicFromChar = CharacterConversions.toAtomicLong(ch, null);
        assertEquals("AtomicLong value should match the char code point", (long) ch.charValue(), atomicFromChar.get());

        // ----- happy path: a primitive char (autoboxed) -----
        AtomicLong atomicFromPrimitive = CharacterConversions.toAtomicLong('a', null);
        assertEquals("AtomicLong value should match the primitive char code point", (long) 'a', atomicFromPrimitive.get());

        // ----- using a mocked Converter (not used by the method) -----
        Converter mockConverter = Mockito.mock(Converter.class);
        AtomicLong atomicWithMock = CharacterConversions.toAtomicLong('b', mockConverter);
        assertEquals("AtomicLong value should still match the char code point when a Converter is supplied", (long) 'b', atomicWithMock.get());

        // ----- error path: an incompatible type should throw ClassCastException -----
        try {
            CharacterConversions.toAtomicLong("not a char", null);
            fail("Expected ClassCastException when passing a non‑character object");
        } catch (ClassCastException expected) {
            // expected exception
        }
    }
}
