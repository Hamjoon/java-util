package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.Map;

import static org.junit.Assert.assertSame;

/**
 * Tests the {@code MapConversions#toStringBuilder(Object, Converter)} method.
 */
public class MapConversions_toStringBuilder_13_SBTest {

    @Test
    public void testToStringBuilder() {
        // Arrange – a simple map with a couple of entries
        Map<String, Integer> map = new CompactMap<>();
        map.put("a", 1);
        map.put("b", 2);

        // Mock a Converter that will be asked to convert the map to a StringBuilder
        Converter converter = Mockito.mock(Converter.class);
        StringBuilder expected = new StringBuilder("mocked conversion");
        Mockito.when(converter.convert(map, StringBuilder.class)).thenReturn(expected);

        // Act – invoke the method under test
        StringBuilder result = MapConversions.toStringBuilder(map, converter);

        // Assert – the returned StringBuilder is exactly the one supplied by the mock
        assertSame("The returned StringBuilder should be the mock's result", expected, result);
        // Verify that the mock was used as expected
        Mockito.verify(converter).convert(map, StringBuilder.class);
    }
}
