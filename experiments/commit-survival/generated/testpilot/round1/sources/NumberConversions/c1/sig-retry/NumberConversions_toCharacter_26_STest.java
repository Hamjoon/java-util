package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.NumberConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class NumberConversions_toCharacter_26_STest {

    @Test
    public void testToCharacter() {
        // Single‑character String (the implementation treats a String of length 1 as a character)
        assertEquals('a', NumberConversions.toCharacter("a", null));

        // Single‑character String (alternative test case)
        assertEquals('Z', NumberConversions.toCharacter("Z", null));

        // Numeric conversions (value is the Unicode code point)
        assertEquals('A', NumberConversions.toCharacter(Integer.valueOf(65), null));   // 65 -> 'A'
        assertEquals('B', NumberConversions.toCharacter(Byte.valueOf((byte) 66), null)); // 66 -> 'B'
        assertEquals('C', NumberConversions.toCharacter(Short.valueOf((short) 67), null)); // 67 -> 'C'
        assertEquals('D', NumberConversions.toCharacter(Long.valueOf(68L), null));      // 68 -> 'D'
        assertEquals('E', NumberConversions.toCharacter(Float.valueOf(69.0f), null));    // 69 -> 'E'
        assertEquals('F', NumberConversions.toCharacter(Double.valueOf(70.0), null));   // 70 -> 'F'

        // When the object cannot be converted directly, the supplied Converter is consulted.
        Converter mockConverter = Mockito.mock(Converter.class);
        Object customObject = new Object();
        Mockito.when(mockConverter.convert(customObject, Character.class)).thenReturn('X');
        assertEquals('X', NumberConversions.toCharacter(customObject, mockConverter));

        // Null source should result in a NullPointerException (as defined by the implementation).
        try {
            NumberConversions.toCharacter(null, null);
            fail("Expected NullPointerException for null source");
        } catch (Exception e) {
            assertThat(e, Matchers.instanceOf(NullPointerException.class));
        }
    }
}
