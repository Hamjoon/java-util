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

        // Act & Assert – direct non‑map value
        Integer fromString = MapConversions.toInt("123", converter);
        assertEquals(Integer.valueOf(123), fromString);

        // Act & Assert – map value (the MapConversions implementation looks for a key named "value")
        CompactMap map = new CompactMap();
        map.put("value", "456");
        Integer fromMap = MapConversions.toInt(map, converter);
        assertEquals(Integer.valueOf(456), fromMap);

        // Act & Assert – null input should safely return null
        Integer fromNull = MapConversions.toInt(null, converter);
        assertNull(fromNull);
    }
}
