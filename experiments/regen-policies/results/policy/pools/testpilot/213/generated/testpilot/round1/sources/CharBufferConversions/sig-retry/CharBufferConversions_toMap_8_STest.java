package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CharBufferConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import java.nio.CharBuffer;
import java.util.Map;
import static org.junit.Assert.*;

import static org.mockito.Mockito.*;

public class CharBufferConversions_toMap_8_STest {

    @Test
    public void testToMap() {
        // Arrange – a CharBuffer containing a map representation using the delimiter
        // expected by CharBufferConversions (entries are separated by '&')
        CharBuffer buffer = CharBuffer.wrap("alpha=one&beta=two&gamma=three");

        // Create a mock Converter that simply returns the supplied value (identity conversion)
        Converter converter = mock(Converter.class);
        // The Converter may be asked to convert keys and values; we just echo the input back.
        when(converter.convert(any(), any())).thenAnswer(invocation -> invocation.getArgument(0));

        // Act – invoke the method under test
        Map<?, ?> result = CharBufferConversions.toMap(buffer, converter);

        // Assert – the map should contain the expected entries
        assertNotNull("Resulting map must not be null", result);
        assertEquals("Map should contain three entries", 3, result.size());
        assertEquals("Value for key 'alpha' is incorrect", "one", result.get("alpha"));
        assertEquals("Value for key 'beta' is incorrect", "two", result.get("beta"));
        assertEquals("Value for key 'gamma' is incorrect", "three", result.get("gamma"));

        // Additional check: passing null should yield null (edge‑case handling)
        assertNull("Passing null should return null", CharBufferConversions.toMap(null, converter));
    }
}
