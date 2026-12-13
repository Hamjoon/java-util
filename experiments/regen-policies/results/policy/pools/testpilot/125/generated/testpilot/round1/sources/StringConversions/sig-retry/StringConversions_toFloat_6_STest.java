// Use this package and copy the imports your test needs.
package com.cedarsoftware.util.convert;

// com.cedarsoftware.util.convert.StringConversions
// static Float toFloat(Object from, Converter converter)
import com.cedarsoftware.util.convert.StringConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class StringConversions_toFloat_6_STest {

    @Test
    public void testToFloat() {
        // null input should return 0.0f (the current implementation returns 0.0f, not null)
        assertEquals(0.0f, StringConversions.toFloat(null, null), 0.0f);

        // String input
        assertEquals(12.34f, StringConversions.toFloat("12.34", null), 0.00001f);

        // Integer input
        assertEquals(5.0f, StringConversions.toFloat(Integer.valueOf(5), null), 0.0f);

        // Double input
        assertEquals(5.5f, StringConversions.toFloat(Double.valueOf(5.5), null), 0.00001f);

        // Boolean true -> 1.0f
        assertEquals(1.0f, StringConversions.toFloat(Boolean.TRUE, null), 0.0f);

        // Boolean false -> 0.0f
        assertEquals(0.0f, StringConversions.toFloat(Boolean.FALSE, null), 0.0f);

        // Custom object conversion via Converter mock
        class MyObj {}
        MyObj obj = new MyObj();

        Converter mockConverter = Mockito.mock(Converter.class);
        Mockito.when(mockConverter.convert(Mockito.eq(obj), Mockito.eq(Float.class)))
               .thenReturn(99.9f);

        Float converted = StringConversions.toFloat(obj, mockConverter);
        assertEquals(99.9f, converted, 0.00001f);
        Mockito.verify(mockConverter).convert(obj, Float.class);
    }
}
