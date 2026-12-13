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

        // Act – conversion from a Map that contains the key "value" with a String
        Map<String, Object> mapWithString = new HashMap<>();
        mapWithString.put("value", "123");
        Byte fromStringMap = MapConversions.toByte(mapWithString, converter);

        // Assert – the map case uses the converter and returns the expected Byte
        assertEquals(Byte.valueOf((byte) 123), fromStringMap);

        // Act – conversion from a Map that contains the key "value" with an Integer
        Map<String, Object> mapWithInteger = new HashMap<>();
        mapWithInteger.put("value", 5);
        Byte fromIntegerMap = MapConversions.toByte(mapWithInteger, converter);

        // Assert – the map case also works for an Integer value
        assertEquals(Byte.valueOf((byte) 5), fromIntegerMap);
    }
}
