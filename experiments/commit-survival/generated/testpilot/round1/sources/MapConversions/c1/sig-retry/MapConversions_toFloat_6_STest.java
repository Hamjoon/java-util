package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactLinkedMap;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

/**
 * Tests for {@link MapConversions#toFloat(Object, Converter)}.
 */
public class MapConversions_toFloat_6_STest {

    @Test
    public void testToFloat() {
        // 1. Null input should return null.
        assertNull("null input must return null", MapConversions.toFloat(null, null));

        // 2. Already a Float should be returned unchanged.
        Float original = 12.34f;
        assertSame("Float instance should be returned unchanged", original,
                MapConversions.toFloat(original, null));

        // 3. Integer should be converted to Float.
        Integer intVal = 7;
        Float intResult = MapConversions.toFloat(intVal, null);
        assertNotNull(intResult);
        assertEquals("Integer 7 should become Float 7.0", 7.0f, intResult, 0.00001f);

        // 4. String representation of a number should be parsed.
        String strVal = "3.1415";
        Float strResult = MapConversions.toFloat(strVal, null);
        assertNotNull(strResult);
        assertEquals("String \"3.1415\" should become Float 3.1415", 3.1415f, strResult, 0.00001f);

        // 5. When a Converter is supplied, it should be used for types it does not handle directly.
        //    We'll pass a CompactLinkedMap and make the mock Converter return a specific Float.
        CompactLinkedMap<String, Object> map = new CompactLinkedMap<>();
        map.put("value", "ignored"); // content is irrelevant – the mock decides the result.

        // Converter is a raw type in this library, so we mock it without generics.
        Converter mockConverter = Mockito.mock(Converter.class);
        Mockito.when(mockConverter.convert(Mockito.eq(Float.class), Mockito.same(map)))
               .thenReturn(9.99f);

        Float convResult = MapConversions.toFloat(map, mockConverter);
        assertNotNull(convResult);
        assertEquals("Converter should supply the Float value", 9.99f, convResult, 0.00001f);
        // Verify that the mock was indeed invoked.
        Mockito.verify(mockConverter, Mockito.times(1))
               .convert(Mockito.eq(Float.class), Mockito.same(map));
    }
}
