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
        // Arrange – create a map with two entries
        Map<String, Integer> source = new CompactMap<>();
        source.put("alpha", 10);
        source.put("beta", 20);

        // Mock a Converter that simply turns any object into its String representation
        Converter converter = Mockito.mock(Converter.class);
        Mockito.when(converter.convert(Mockito.any(), Mockito.eq(String.class)))
               .thenAnswer(invocation -> {
                   Object arg = invocation.getArgument(0);
                   return arg == null ? "null" : arg.toString();
               });

        // Act – invoke the method under test
        StringBuffer result = MapConversions.toStringBuffer(source, converter);

        // Assert – the result must be a non‑null StringBuffer containing the expected map text
        assertNotNull("Resulting StringBuffer should not be null", result);
        String text = result.toString();

        // The default map format is "{key1=value1, key2=value2}"
        assertThat(text, startsWith("{"));
        assertThat(text, endsWith("}"));
        assertThat(text, both(containsString("alpha=10")).and(containsString("beta=20")));

        // Verify that the converter was called exactly once for each map entry value
        Mockito.verify(converter, Mockito.times(2))
               .convert(Mockito.any(), Mockito.eq(String.class));
    }
}
