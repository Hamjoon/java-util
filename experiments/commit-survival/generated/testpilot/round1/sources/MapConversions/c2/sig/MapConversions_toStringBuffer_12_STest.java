package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactLinkedMap;
import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class MapConversions_toStringBuffer_12_STest {

    @Test
    public void testToStringBuffer() {
        // Arrange – create a map with two entries
        CompactLinkedMap map = new CompactLinkedMap();
        map.put("alpha", "first");
        map.put("beta", 42);

        // Create a mock Converter – it should never be invoked for a map conversion
        Converter mockConverter = Mockito.mock(Converter.class);
        Mockito.when(mockConverter.convert(Mockito.any(), Mockito.eq(String.class)))
               .thenReturn("should-not-be-used");

        // Act – invoke the method under test
        StringBuffer result = MapConversions.toStringBuffer(map, mockConverter);
        String text = result.toString();

        // Assert – the result must be a brace‑enclosed, comma‑separated list of key=value pairs
        assertThat(text, startsWith("{"));
        assertThat(text, endsWith("}"));
        // The order is deterministic because CompactLinkedMap preserves insertion order
        assertThat(text, containsString("alpha=" + StringUtilities.quoteIfNeeded("first")));
        assertThat(text, containsString("beta=" + StringUtilities.quoteIfNeeded(42)));
        // Ensure there is exactly one comma separating the two entries
        assertEquals(1, text.chars().filter(ch -> ch == ',').count());

        // Verify that the converter was never called (map handling is internal)
        Mockito.verifyZeroInteractions(mockConverter);
    }
}
