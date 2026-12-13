package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.Map;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import static org.junit.Assert.*;

public class MapConversions_toStringBuffer_12_SBTest {

    @Test
    public void testToStringBuffer() {
        // Arrange – create a map that satisfies MapConversions.toStringBuffer contract.
        // The map must contain a key named "value" (or "_v") whose associated value will be
        // used as the content of the resulting StringBuffer.
        Map<String, Object> source = new CompactMap<>();
        source.put("value", "alpha=10, beta=20");

        // Mock a Converter that simply turns any object into its String representation.
        Converter converter = Mockito.mock(Converter.class);
        Mockito.when(converter.convert(Mockito.any(), Mockito.eq(String.class)))
               .thenAnswer(invocation -> {
                   Object arg = invocation.getArgument(0);
                   return arg == null ? "null" : arg.toString();
               });

        // Act – invoke the method under test.
        StringBuffer result = MapConversions.toStringBuffer(source, converter);

        // Assert – the result must be a non‑null StringBuffer containing the expected text.
        assertNotNull("Resulting StringBuffer should not be null", result);
        String text = result.toString();

        // The content should match the value we supplied in the map.
        assertThat(text, is("alpha=10, beta=20"));

        // Verify that the converter was called exactly once for the "value" entry.
        Mockito.verify(converter, Mockito.times(1))
               .convert(Mockito.any(), Mockito.eq(String.class));
    }
}
