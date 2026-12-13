package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link MapConversions#toDouble(Object, Converter)}.
 */
public class MapConversions_toDouble_7_STest {

    @Test
    public void testToDouble() {
        // 1. Direct Double instance – should be returned unchanged.
        Double d = 5.5;
        assertEquals(d, MapConversions.toDouble(d, null));

        // 2. Integer (or any Number) – should be converted via doubleValue().
        Integer i = 10;
        assertEquals(Double.valueOf(10.0), MapConversions.toDouble(i, null));

        // 3. Numeric String – should be parsed.
        String numericString = "3.14";
        assertEquals(Double.valueOf(3.14), MapConversions.toDouble(numericString, null));

        // 4. Non‑numeric String – parsing fails, result should be null.
        String badString = "not a number";
        assertNull(MapConversions.toDouble(badString, null));

        // 5. Null input – should return null.
        assertNull(MapConversions.toDouble(null, null));

        // 6. Unknown type – the supplied Converter should be invoked.
        class Foo { }
        Foo foo = new Foo();

        @SuppressWarnings("unchecked")
        Converter mockConverter = Mockito.mock(Converter.class);
        Mockito.when(mockConverter.convert(Mockito.eq(foo), Mockito.eq(Double.class)))
               .thenReturn(42.0);

        assertEquals(Double.valueOf(42.0), MapConversions.toDouble(foo, mockConverter));

        // Verify that the mock was indeed called once with the expected arguments.
        Mockito.verify(mockConverter, Mockito.times(1))
               .convert(Mockito.eq(foo), Mockito.eq(Double.class));
    }
}
