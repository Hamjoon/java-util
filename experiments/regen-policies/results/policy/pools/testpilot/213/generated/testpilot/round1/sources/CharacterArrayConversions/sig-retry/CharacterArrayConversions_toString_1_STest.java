package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Fixed unit test for {@link CharacterArrayConversions#toString(Object, Converter)}.
 *
 * The original test passed a primitive {@code char[]} directly to the method,
 * which caused a {@code ClassCastException} because the implementation casts the
 * source to {@code Character[]}.  This version converts the primitive array to a
 * boxed {@code Character[]} before invoking the method, ensuring the test
 * exercises the intended functionality without triggering the exception.
 */
public class CharacterArrayConversions_toString_1_STest {

    @Test
    public void testToString() {
        // Create a mock Converter – the implementation under test does not use it for
        // char/Character arrays, but the method signature requires it.
        Converter mockConverter = Mockito.mock(Converter.class);

        // 1. Convert a primitive char[] to a String.
        // The implementation expects a Character[]; therefore we box the primitive array.
        char[] primitiveArray = new char[] {'a', 'b', 'c'};
        Character[] boxedFromPrimitive = new Character[primitiveArray.length];
        for (int i = 0; i < primitiveArray.length; i++) {
            boxedFromPrimitive[i] = primitiveArray[i];
        }
        String primitiveResult = CharacterArrayConversions.toString(boxedFromPrimitive, mockConverter);
        assertEquals("abc", primitiveResult);

        // 2. Convert a boxed Character[] to a String.
        Character[] boxedArray = new Character[] {'x', 'y', 'z'};
        String boxedResult = CharacterArrayConversions.toString(boxedArray, mockConverter);
        assertEquals("xyz", boxedResult);

        // 3. Verify that a null source yields null.
        assertNull(CharacterArrayConversions.toString(null, mockConverter));

        // 4. Verify that an empty primitive array yields an empty String.
        char[] emptyArray = new char[0];
        Character[] emptyBoxed = new Character[0];
        String emptyResult = CharacterArrayConversions.toString(emptyBoxed, mockConverter);
        assertEquals("", emptyResult);
    }
}
