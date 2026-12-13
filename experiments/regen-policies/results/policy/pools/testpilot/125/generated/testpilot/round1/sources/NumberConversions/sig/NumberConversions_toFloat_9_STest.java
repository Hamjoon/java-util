package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.NumberConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link NumberConversions#toFloat(Object, Converter)}.
 */
public class NumberConversions_toFloat_9_STest {

    @Test
    public void testToFloat() {
        // primitive wrapper / Number instances
        assertEquals(10.0f, NumberConversions.toFloat(Integer.valueOf(10), null), 0.00001f);
        assertEquals(3.14f, NumberConversions.toFloat(Float.valueOf(3.14f), null), 0.00001f);
        assertEquals(7.0f, NumberConversions.toFloat(Long.valueOf(7L), null), 0.00001f);

        // String parsing
        assertEquals(5.5f, NumberConversions.toFloat("5.5", null), 0.00001f);
        assertEquals(-2.25f, NumberConversions.toFloat("-2.25", null), 0.00001f);

        // Null handling – expected to return 0.0f
        assertEquals(0.0f, NumberConversions.toFloat(null, null), 0.00001f);

        // Converter usage for a type that NumberConversions cannot handle directly
        Converter mockConverter = Mockito.mock(Converter.class);
        Object customObject = new Object();
        Mockito.when(mockConverter.convert(customObject, Float.class)).thenReturn(2.5f);

        float result = NumberConversions.toFloat(customObject, mockConverter);
        assertEquals(2.5f, result, 0.00001f);

        // Verify that the converter was actually invoked
        Mockito.verify(mockConverter).convert(customObject, Float.class);
    }
}
