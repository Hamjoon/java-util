package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.Map;

import static org.junit.Assert.assertSame;

/**
 * Tests the {@code MapConversions#toStringBuilder(Object, Converter)} method.
 *
 * The original test failed because {@code MapConversions.toStringBuilder} validates that the
 * source {@code Map} contains a special key – either {@code "value"} or {@code "_v"} – before it
 * attempts the conversion.  Adding such a key satisfies the pre‑condition and allows the mocked
 * {@link Converter} to be invoked as expected.
 */
public class MapConversions_toStringBuilder_13_SBTest {

    @Test
    public void testToStringBuilder() {
        // Arrange – a simple map with a couple of entries and the required "value" key
        Map<String, Object> map = new CompactMap<>();
        map.put("a", 1);
        map.put("b", 2);
        // The conversion logic expects a "value" (or "_v") entry; the actual value is irrelevant
        // for the mock because we only verify that the map is passed unchanged.
        map.put("value", "placeholder");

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
