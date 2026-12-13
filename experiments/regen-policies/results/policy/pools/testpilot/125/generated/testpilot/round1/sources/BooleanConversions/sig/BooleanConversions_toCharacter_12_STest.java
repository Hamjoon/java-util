package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.BooleanConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link BooleanConversions#toCharacter(Object, Converter)}.
 */
public class BooleanConversions_toCharacter_12_STest {

    @Test
    public void testToCharacter() {
        // Boolean true → 'Y'
        assertEquals('Y', BooleanConversions.toCharacter(Boolean.TRUE, null));

        // Boolean false → 'N'
        assertEquals('N', BooleanConversions.toCharacter(Boolean.FALSE, null));

        // String → first character
        assertEquals('a', BooleanConversions.toCharacter("abc", null));

        // Number (Integer) → char value of the number
        assertEquals('B', BooleanConversions.toCharacter(Integer.valueOf(66), null));

        // null input → null character
        assertEquals('\0', BooleanConversions.toCharacter(null, null));

        // Custom object – conversion delegated to the supplied Converter
        Object custom = new Object();
        Converter mockConverter = Mockito.mock(Converter.class);
        Mockito.when(mockConverter.convert(custom, Character.class)).thenReturn('Z');

        assertEquals('Z', BooleanConversions.toCharacter(custom, mockConverter));

        // Verify that the converter was actually invoked
        Mockito.verify(mockConverter).convert(custom, Character.class);
    }
}
