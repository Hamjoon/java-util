package com.cedarsoftware.util.convert;

import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link CharacterArrayConversions#toString(Object, Converter)}.
 */
public class CharacterArrayConversions_toString_1_SUTest {

    @Test
    public void testToString() {
        // ----- 1. Primitive char[] conversion -----
        char[] primitive = new char[] { 'h', 'e', 'l', 'l', 'o' };
        String primitiveResult = CharacterArrayConversions.toString(primitive, null);
        assertEquals("hello", primitiveResult);

        // ----- 2. Wrapper Character[] conversion -----
        Character[] wrapper = new Character[] { 'J', 'U', 'N', 'I', 'T' };
        String wrapperResult = CharacterArrayConversions.toString(wrapper, null);
        assertEquals("JUNIT", wrapperResult);

        // ----- 3. Null input should yield null -----
        assertNull(CharacterArrayConversions.toString(null, null));

        // ----- 4. Verify that a Converter is NOT consulted for char[] -----
        Converter mockConverter = Mockito.mock(Converter.class);
        CharacterArrayConversions.toString(primitive, mockConverter);
        // No interaction with the mock means the conversion is performed directly.
        Mockito.verifyZeroInteractions(mockConverter);
    }
}
