package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.Map;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.is;

/**
 * Fixed unit test for {@link MapConversions#toLong(Object, Converter)}.
 *
 * The original test failed with a {@code ClassCastException} because the
 * implementation of {@code MapConversions.toLong} expects the first value
 * inside a {@code Map} argument to be another {@code Map}.  Supplying a plain
 * {@code String} caused the cast to fail.  The test now supplies a nested map
 * that matches the expected structure and verifies that the supplied
 * {@code Converter} is invoked correctly.
 */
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
        //    MapConversions extracts the first entry's value (which must be a
        //    Map) and delegates the conversion to the supplied Converter.
        // --------------------------------------------------------------------
        // Prepare a map whose first value is itself a map.
        Map<String, Object> innerMap = new CompactMap<>();
        innerMap.put("value", "9876");               // the actual payload

        Map<String, Object> outerMap = new CompactMap<>();
        outerMap.put("someKey", innerMap);           // MapConversions will see this

        // Mock a Converter that knows how to turn the inner map into a Long.
        Converter mockConverter = Mockito.mock(Converter.class);
        Mockito.when(mockConverter.convert(innerMap, Long.class)).thenReturn(9876L);

        // Invoke the method under test.
        Long resultFromMap = MapConversions.toLong(outerMap, mockConverter);

        // Verify the result and that the converter was used exactly once.
        assertThat("Map value should be converted to Long via the Converter", resultFromMap, is(9876L));
        Mockito.verify(mockConverter, Mockito.times(1)).convert(innerMap, Long.class);
    }
}
