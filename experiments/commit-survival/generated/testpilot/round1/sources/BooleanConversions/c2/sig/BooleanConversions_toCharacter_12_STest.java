package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.BooleanConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class BooleanConversions_toCharacter_12_STest {

    @Test
    public void testToCharacter() {
        // Direct conversions without a Converter
        assertEquals('A', BooleanConversions.toCharacter('A', null));
        assertEquals('B', BooleanConversions.toCharacter("B", null));
        assertEquals('1', BooleanConversions.toCharacter(Boolean.TRUE, null));
        assertEquals('0', BooleanConversions.toCharacter(Boolean.FALSE, null));
        assertEquals('A', BooleanConversions.toCharacter(65, null)); // 65 == 'A'

        // Conversion that requires a custom Converter
        Converter mockConverter = Mockito.mock(Converter.class);
        Object customObject = new Object();
        Mockito.when(mockConverter.convert(customObject, Character.class)).thenReturn('Z');

        char result = BooleanConversions.toCharacter(customObject, mockConverter);
        assertEquals('Z', result);
        Mockito.verify(mockConverter).convert(customObject, Character.class);
    }
}
