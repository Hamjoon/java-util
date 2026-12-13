package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CharacterConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class CharacterConversions_toFloat_7_STest {

    @Test
    public void testToFloat() {
        // Mock a Converter that will be used for types other than Character
        Converter mockConverter = mock(Converter.class);

        // 1. Conversion of a Character – should return its Unicode code point as float
        float charResult = CharacterConversions.toFloat('A', mockConverter);
        assertEquals(65.0f, charResult, 0.00001f); // 'A' == 65

        // 2. Conversion of a Number – the method delegates to the Converter,
        //    so we need to stub that behaviour.
        Integer intValue = Integer.valueOf(42);
        when(mockConverter.convert(intValue, Float.class)).thenReturn(42.0f);
        float intResult = CharacterConversions.toFloat(intValue, mockConverter);
        assertEquals(42.0f, intResult, 0.00001f);
        verify(mockConverter, times(1)).convert(intValue, Float.class);

        // 3. Conversion of an unknown type – should also delegate to the Converter
        class Dummy {}
        Dummy dummy = new Dummy();
        when(mockConverter.convert(dummy, Float.class)).thenReturn(7.5f);
        float dummyResult = CharacterConversions.toFloat(dummy, mockConverter);
        assertEquals(7.5f, dummyResult, 0.00001f);
        verify(mockConverter, times(1)).convert(dummy, Float.class);
    }
}
