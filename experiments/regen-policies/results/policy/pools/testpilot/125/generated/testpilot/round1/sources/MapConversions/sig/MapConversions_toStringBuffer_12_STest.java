package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class MapConversions_toStringBuffer_12_STest {

    @Test
    public void testToStringBuffer() {
        // Arrange – create a map with a few entries, including a null value
        CompactMap<String, Object> map = new CompactMap<>();
        map.put("a", 1);
        map.put("b", null);
        map.put("c", "test");

        // Mock a Converter that simply returns the String representation of the value
        Converter converter = Mockito.mock(Converter.class);
        Mockito.when(converter.convert(Mockito.any(), Mockito.eq(String.class)))
               .thenAnswer(invocation -> {
                   Object arg = invocation.getArgument(0);
                   return arg == null ? "null" : arg.toString();
               });

        // Act – invoke the method under test
        StringBuffer result = MapConversions.toStringBuffer(map, converter);

        // Assert – the buffer should contain a map‑like representation
        // The order of entries in a CompactMap is deterministic (insertion order)
        String expected = "{a=1, b=null, c=test}";
        assertThat(result.toString(), is(expected));

        // Verify that the converter was called exactly once per entry
        Mockito.verify(converter, Mockito.times(3))
               .convert(Mockito.any(), Mockito.eq(String.class));
    }
}
