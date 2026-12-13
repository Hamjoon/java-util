package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CharacterConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link CharacterConversions#toShort(Object, Converter)}.
 */
public class CharacterConversions_toShort_4_STest {

    @Test
    public void testToShort() {
        // Direct conversions that do not require a custom Converter
        assertEquals((short) 65, CharacterConversions.toShort('A', null));               // char -> short
        assertEquals((short) 123, CharacterConversions.toShort((short) 123, null));     // short -> short
        assertEquals((short) 42, CharacterConversions.toShort(Integer.valueOf(42), null)); // Integer -> short
        assertEquals((short) 7, CharacterConversions.toShort("7", null));               // numeric String -> short
        assertEquals((short) 0, CharacterConversions.toShort(null, null));              // null -> short (default 0)

        // Conversion that requires a custom Converter (unsupported type)
        Object customObject = new Object();
        Converter mockConverter = Mockito.mock(Converter.class);
        // The mock is programmed to return a Character with value 99 when asked to convert the custom object
        Mockito.when(mockConverter.convert(customObject, Character.class))
               .thenReturn(Character.valueOf((char) 99));

        short converted = CharacterConversions.toShort(customObject, mockConverter);
        assertEquals((short) 99, converted);

        // Verify that the mock Converter was actually invoked with the expected arguments
        Mockito.verify(mockConverter).convert(customObject, Character.class);
    }
}
