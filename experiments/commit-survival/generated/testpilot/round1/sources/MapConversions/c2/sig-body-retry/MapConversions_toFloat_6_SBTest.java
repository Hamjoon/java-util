package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactLinkedMap;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class MapConversions_toFloat_6_SBTest {

    @Test
    public void testToFloat() {
        // ------------------------------------------------------------
        // 1. Direct conversion from a Number (Integer) – no converter needed.
        // ------------------------------------------------------------
        Integer intValue = 42;
        Float fromInt = MapConversions.toFloat(intValue, null);
        assertThat("Integer should be converted to Float preserving the value",
                fromInt, is(42.0f));

        // ------------------------------------------------------------
        // 2. Conversion from a numeric String – no converter needed.
        // ------------------------------------------------------------
        String numericString = "3.1415";
        Float fromString = MapConversions.toFloat(numericString, null);
        // closeTo works with double values, so cast the Float to double for the matcher
        assertThat("String containing a float should be parsed correctly",
                (double) fromString, closeTo(3.1415, 0.0001));

        // ------------------------------------------------------------
        // 3. Conversion of an arbitrary object using a mocked Converter.
        // ------------------------------------------------------------
        // Create a dummy object that the real MapConversions cannot handle on its own.
        Object customObject = new Object();

        // Mock a Converter that knows how to turn the custom object into a Float.
        Converter mockConverter = Mockito.mock(Converter.class);
        Mockito.when(mockConverter.convert(customObject, Float.class)).thenReturn(7.77f);

        Float fromCustom = MapConversions.toFloat(customObject, mockConverter);
        assertThat("Mocked converter should be invoked and its result returned",
                fromCustom, is(7.77f));

        // Verify that the mock was indeed called with the expected arguments.
        Mockito.verify(mockConverter, Mockito.times(1))
                .convert(customObject, Float.class);

        // ------------------------------------------------------------
        // 4. Conversion from a map that contains a Float value under the key "value".
        // ------------------------------------------------------------
        CompactLinkedMap<String, Object> map = new CompactLinkedMap<>();
        map.put("value", 12.34f);
        Float fromMap = MapConversions.toFloat(map, null);
        assertThat("Map containing a Float under key 'value' should be extracted",
                fromMap, is(12.34f));

        // ------------------------------------------------------------
        // 5. Null input should yield null output (no exception).
        // ------------------------------------------------------------
        Float fromNull = MapConversions.toFloat(null, null);
        assertNull("Null input must result in null output", fromNull);
    }
}
