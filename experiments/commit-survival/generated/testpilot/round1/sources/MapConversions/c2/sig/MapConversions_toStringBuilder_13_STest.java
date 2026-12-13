package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactLinkedMap;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class MapConversions_toStringBuilder_13_STest {

    @Test
    public void testToStringBuilder() {
        // Arrange – create a map with two entries
        CompactLinkedMap map = new CompactLinkedMap();
        map.put("first", 1);
        map.put("second", 2);

        // Mock a Converter that pretends to convert any value to a String
        Converter converter = Mockito.mock(Converter.class);
        Mockito.when(converter.convert(Mockito.any(), Mockito.eq(String.class)))
               .thenAnswer(invocation -> {
                   Object value = invocation.getArgument(0);
                   return "converted:" + value;
               });

        // Act – invoke the method under test
        StringBuilder sb = MapConversions.toStringBuilder(map, converter);

        // Assert – the result must not be null and must contain the expected text
        assertNotNull("StringBuilder should not be null", sb);
        String result = sb.toString();

        // The keys must appear unchanged
        assertThat(result, both(containsString("first")).and(containsString("second")));

        // The values must be the result of the mocked conversion
        assertThat(result, both(containsString("converted:1")).and(containsString("converted:2")));

        // Verify that the converter was called exactly once per map entry
        Mockito.verify(converter, Mockito.times(2))
               .convert(Mockito.any(), Mockito.eq(String.class));
    }
}
