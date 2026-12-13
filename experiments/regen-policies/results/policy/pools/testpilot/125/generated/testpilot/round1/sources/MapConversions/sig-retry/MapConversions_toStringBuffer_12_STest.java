package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class MapConversions_toStringBuffer_12_STest {

    @Test
    public void testToStringBuffer_usesValueKey() {
        // Arrange – create a map that satisfies the contract for Map → StringBuffer conversion.
        // The conversion logic requires a key named "value" (or "_v") whose associated value
        // will be turned into a StringBuffer.
        CompactMap<String, Object> map = new CompactMap<>();
        map.put("value", "expectedString");

        // Mock a Converter that simply returns the String representation of the supplied value.
        Converter converter = Mockito.mock(Converter.class);
        Mockito.when(converter.convert(Mockito.any(), Mockito.eq(String.class)))
               .thenAnswer(invocation -> {
                   Object arg = invocation.getArgument(0);
                   return arg == null ? "null" : arg.toString();
               });

        // Act – invoke the method under test.
        StringBuffer result = MapConversions.toStringBuffer(map, converter);

        // Assert – the buffer should contain the string representation of the "value" entry.
        assertThat(result.toString(), is("expectedString"));

        // Verify that the converter was called exactly once (once per the required "value" key).
        Mockito.verify(converter, Mockito.times(1))
               .convert(Mockito.any(), Mockito.eq(String.class));
    }

    @Test
    public void testToStringBuffer_usesUnderscoreVKey() {
        // Arrange – same test but using the alternative "_v" key.
        CompactMap<String, Object> map = new CompactMap<>();
        map.put("_v", 12345); // an Integer to prove conversion works for non‑String objects

        Converter converter = Mockito.mock(Converter.class);
        Mockito.when(converter.convert(Mockito.any(), Mockito.eq(String.class)))
               .thenAnswer(invocation -> {
                   Object arg = invocation.getArgument(0);
                   return arg == null ? "null" : arg.toString();
               });

        // Act
        StringBuffer result = MapConversions.toStringBuffer(map, converter);

        // Assert – the buffer should contain the string form of the integer.
        assertThat(result.toString(), is("12345"));

        // Verify conversion was invoked once.
        Mockito.verify(converter, Mockito.times(1))
               .convert(Mockito.any(), Mockito.eq(String.class));
    }
}
