package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactLinkedMap;
import org.junit.Test;
import org.mockito.Mockito;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import static org.junit.Assert.*;

public class MapConversions_toString_11_SBTest {

    @Test
    public void testToString() {
        // -----------------------------------------------------------------
        // Arrange – create a predictable inner map and a mock Converter.
        // The outer map must contain the special key "value" (or "_v") that
        // MapConversions.toString() looks for.  The inner map holds the data
        // we actually want to render as a string.
        // -----------------------------------------------------------------
        CompactLinkedMap innerMap = new CompactLinkedMap();
        innerMap.put("a", 1);
        innerMap.put("b", 2);

        CompactLinkedMap outerMap = new CompactLinkedMap();
        outerMap.put("value", innerMap);          // required key for conversion

        Converter converter = Mockito.mock(Converter.class);
        // The mock will convert any object to a String prefixed with "C"
        Mockito.when(converter.convert(Mockito.any(), Mockito.eq(String.class)))
               .thenAnswer(invocation -> "C" + invocation.getArgument(0).toString());

        // -----------------------------------------------------------------
        // Act – invoke the method under test.
        // -----------------------------------------------------------------
        String result = MapConversions.toString(outerMap, converter);

        // -----------------------------------------------------------------
        // Assert – the result must contain the converted key/value pairs in
        // insertion order and follow the standard map string format.
        // -----------------------------------------------------------------
        assertNotNull(result);
        assertThat(result, startsWith("{"));
        assertThat(result, endsWith("}"));
        // CompactLinkedMap preserves insertion order, so we expect "Ca=C1, Cb=C2"
        assertThat(result, containsString("Ca=C1"));
        assertThat(result, containsString("Cb=C2"));
        // Ensure the two pairs are separated by a comma and a space.
        assertThat(result, containsString(", "));
    }
}
