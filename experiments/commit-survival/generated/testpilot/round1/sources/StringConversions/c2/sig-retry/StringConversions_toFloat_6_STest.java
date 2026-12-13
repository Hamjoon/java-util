package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.StringConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link StringConversions#toFloat(Object, Converter)}.
 */
public class StringConversions_toFloat_6_STest {

    @Test
    public void testToFloat() {
        // 1. Null source should return 0.0f (the method's default for null)
        Float nullResult = StringConversions.toFloat(null, null);
        assertNotNull("Null source must not return null (returns 0.0f)", nullResult);
        assertEquals("Null source must produce 0.0f", 0.0f, nullResult, 0.00001f);

        // 2. Source already a Float should be returned unchanged (value equality)
        Float originalFloat = 5.5f;
        Float resultFloat = StringConversions.toFloat(originalFloat, null);
        assertEquals("Float source should be returned unchanged", originalFloat, resultFloat, 0.00001f);

        // 3. Source is a Double – should be converted to Float preserving the numeric value
        Double sourceDouble = 7.89;
        Float fromDouble = StringConversions.toFloat(sourceDouble, null);
        assertEquals("Double should be converted to Float", sourceDouble.floatValue(), fromDouble, 0.00001f);

        // 4. Source is a numeric String – whitespace should be ignored and value parsed
        Float fromString = StringConversions.toFloat("  12.34  ", null);
        assertEquals("String numeric value should be parsed to Float", 12.34f, fromString, 0.00001f);

        // 5. Source is an arbitrary object – conversion should be delegated to the supplied Converter
        Object customObj = new Object();
        Converter mockConverter = Mockito.mock(Converter.class);
        Mockito.when(mockConverter.convert(customObj, Float.class)).thenReturn(9.99f);

        Float fromCustom = StringConversions.toFloat(customObj, mockConverter);
        assertEquals("Custom object should be converted via Converter", 9.99f, fromCustom, 0.00001f);
        Mockito.verify(mockConverter).convert(customObj, Float.class);
    }
}
