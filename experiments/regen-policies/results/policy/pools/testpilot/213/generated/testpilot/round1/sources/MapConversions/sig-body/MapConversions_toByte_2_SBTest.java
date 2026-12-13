package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class MapConversions_toByte_2_SBTest {

    @Test
    public void testToByte() {
        // Arrange – a mock Converter that knows how to turn a String or Integer into a Byte
        Converter converter = Mockito.mock(Converter.class);
        Mockito.when(converter.convert("123", Byte.class)).thenReturn((byte) 123);
        Mockito.when(converter.convert(5, Byte.class)).thenReturn((byte) 5);

        // Act – conversion from a Map that contains the key "value"
        Map<String, Object> map = new HashMap<>();
        map.put("value", "123");
        Byte fromMap = MapConversions.toByte(map, converter);

        // Assert – the map case uses the converter and returns the expected Byte
        assertEquals(Byte.valueOf((byte) 123), fromMap);

        // Act – conversion from a plain Integer (no map involved)
        Byte fromInteger = MapConversions.toByte(5, converter);

        // Assert – the direct value case also returns the expected Byte
        assertEquals(Byte.valueOf((byte) 5), fromInteger);
    }
}
