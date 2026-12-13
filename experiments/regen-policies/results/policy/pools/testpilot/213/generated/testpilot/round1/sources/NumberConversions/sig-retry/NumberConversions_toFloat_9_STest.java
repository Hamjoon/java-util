package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.NumberConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

/**
 * Tests for {@link NumberConversions#toFloat(Object, Converter)}.
 */
public class NumberConversions_toFloat_9_STest {

    @Test
    public void testToFloat() {
        // 1. Direct Number conversion – Integer should be converted to its float value.
        assertEquals(10.0f, NumberConversions.toFloat(Integer.valueOf(10), null), 0.00001f);

        // 2. String conversion – a numeric string should be parsed as a float.
        assertEquals(2.5f, NumberConversions.toFloat("2.5", null), 0.00001f);

        // 3. Null handling – the method is expected to return 0.0f for a null source.
        assertEquals(0.0f, NumberConversions.toFloat(null, null), 0.00001f);

        // 4. Fallback to a custom Converter for an unsupported type (Boolean in this case).
        Converter mockConverter = Mockito.mock(Converter.class);
        // Note: Converter's signature is <T> T convert(Object source, Class<T> targetClass)
        Mockito.when(mockConverter.convert(Mockito.eq(Boolean.TRUE), Mockito.eq(Float.class)))
               .thenReturn(7.5f);

        float converted = NumberConversions.toFloat(Boolean.TRUE, mockConverter);
        assertEquals(7.5f, converted, 0.00001f);
        Mockito.verify(mockConverter).convert(Mockito.eq(Boolean.TRUE), Mockito.eq(Float.class));
    }
}
