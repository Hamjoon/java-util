package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CharacterConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class CharacterConversions_toInt_5_SBTest {

    @Test
    public void testToInt() {
        // Direct conversion from a Character – should return the Unicode code point.
        assertEquals(65, CharacterConversions.toInt('A', null));

        // Direct conversion from a single‑character String – should return the code point of the first char.
        assertEquals(90, CharacterConversions.toInt("Z", null));

        // Direct conversion from a Number – the numeric value should be returned unchanged.
        assertEquals(5, CharacterConversions.toInt(Integer.valueOf(5), null));
        assertEquals(12, CharacterConversions.toInt(Long.valueOf(12L), null));

        // When the source object cannot be handled directly, the method should delegate to the supplied Converter.
        Converter mockConverter = Mockito.mock(Converter.class);
        Mockito.when(mockConverter.convert("123", Integer.class)).thenReturn(123);
        assertEquals(123, CharacterConversions.toInt("123", mockConverter));

        // Null source should result in a NullPointerException (the method does not accept null as a valid input).
        try {
            CharacterConversions.toInt(null, null);
            fail("Expected NullPointerException for null source");
        } catch (NullPointerException ignored) {
            // Expected exception
        }
    }
}
