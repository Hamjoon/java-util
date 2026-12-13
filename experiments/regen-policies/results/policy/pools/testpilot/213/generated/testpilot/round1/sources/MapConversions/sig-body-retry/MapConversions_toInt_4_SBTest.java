package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class MapConversions_toInt_4_SBTest {

    @Test
    public void testToInt() {
        // Create a mock Converter
        Converter converter = Mockito.mock(Converter.class);

        // -------------------------------------------------
        // 1) Map that contains a recognized VALUE key ("value")
        // -------------------------------------------------
        Map<String, Object> mapWithValue = new HashMap<>();
        mapWithValue.put("value", "99");               // the raw value is a String
        // The MapConversions implementation should extract the value associated with the key
        // and then ask the Converter to turn it into an Integer.
        Mockito.when(converter.convert("99", Integer.class)).thenReturn(99);

        Integer fromMap = MapConversions.toInt(mapWithValue, converter);
        assertEquals(Integer.valueOf(99), fromMap);

        // -------------------------------------------------
        // 2) Map that does NOT contain any of the VALUE_KEYS
        //    – MapConversions should reject it with an IllegalArgumentException.
        // -------------------------------------------------
        Map<String, Object> mapWithoutValueKey = new HashMap<>();
        mapWithoutValueKey.put("other", "data");

        try {
            MapConversions.toInt(mapWithoutValueKey, converter);
            fail("Expected IllegalArgumentException because the map lacks a recognised value key");
        } catch (IllegalArgumentException e) {
            // expected – verify the message contains the expected hint
            assertTrue(e.getMessage().contains("must include"));
        }

        // -------------------------------------------------
        // 3) Direct non‑map object (e.g., a plain String)
        //    – the object itself should be passed to the Converter.
        // -------------------------------------------------
        String rawString = "123";
        Mockito.when(converter.convert(rawString, Integer.class)).thenReturn(123);

        Integer fromString = MapConversions.toInt(rawString, converter);
        assertEquals(Integer.valueOf(123), fromString);
    }
}
