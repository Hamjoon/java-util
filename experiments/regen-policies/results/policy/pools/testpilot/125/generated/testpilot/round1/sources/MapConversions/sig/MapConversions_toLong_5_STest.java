package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.Map;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class MapConversions_toLong_5_STest {

    @Test
    public void testToLong() {
        // --------------------------------------------------------------------
        // 1. Direct conversion from a numeric String – no Converter needed.
        // --------------------------------------------------------------------
        Object stringNumber = "12345";
        Long resultFromString = MapConversions.toLong(stringNumber, null);
        assertThat("String numeric value should be parsed to Long", resultFromString, is(12345L));

        // --------------------------------------------------------------------
        // 2. Direct conversion from a Number – no Converter needed.
        // --------------------------------------------------------------------
        Object intNumber = Integer.valueOf(67);
        Long resultFromInt = MapConversions.toLong(intNumber, null);
        assertThat("Integer value should be converted to Long", resultFromInt, is(67L));

        // --------------------------------------------------------------------
        // 3. Conversion from a Map using a Converter.
        //    MapConversions is expected to extract the first value and delegate
        //    the conversion to the supplied Converter.
        // --------------------------------------------------------------------
        // Prepare a map with a single entry.
        Map<String, Object> map = new CompactMap<>();
        map.put("someKey", "9876");

        // Mock a Converter that knows how to turn the map's value into a Long.
        Converter mockConverter = Mockito.mock(Converter.class);
        Mockito.when(mockConverter.convert("9876", Long.class)).thenReturn(9876L);

        // Invoke the method under test.
        Long resultFromMap = MapConversions.toLong(map, mockConverter);

        // Verify the result and that the converter was used exactly once.
        assertThat("Map value should be converted to Long via the Converter", resultFromMap, is(9876L));
        Mockito.verify(mockConverter, Mockito.times(1)).convert("9876", Long.class);
    }
}
