package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;

public class MapConversions_toInt_4_SBTest {

    @Test
    public void testToInt() {
        // Arrange – create a mock Converter that knows how to turn a String into an Integer
        Converter converter = Mockito.mock(Converter.class);
        Mockito.when(converter.convert("123", Integer.class)).thenReturn(123);
        Mockito.when(converter.convert("456", Integer.class)).thenReturn(456);

        // Act & Assert – map value with key "value" containing "123"
        CompactMap map1 = new CompactMap();
        map1.put("value", "123");
        Integer fromMap1 = MapConversions.toInt(map1, converter);
        assertEquals(Integer.valueOf(123), fromMap1);

        // Act & Assert – map value with key "value" containing "456"
        CompactMap map2 = new CompactMap();
        map2.put("value", "456");
        Integer fromMap2 = MapConversions.toInt(map2, converter);
        assertEquals(Integer.valueOf(456), fromMap2);

        // Act & Assert – null input should safely return null
        Integer fromNull = MapConversions.toInt(null, converter);
        assertNull(fromNull);
    }
}
