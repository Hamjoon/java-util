package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.MapConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class MapConversions_toString_11_SBUTest {

    @Test
    public void testToString() {
        // Arrange – create a map with two entries of different types
        Map<String, Object> source = new HashMap<>();
        source.put("intKey", 42);
        source.put("boolKey", Boolean.TRUE);

        // Mock a Converter that converts any value to a predictable String
        @SuppressWarnings("unchecked")
        Converter<String> mockConverter = Mockito.mock(Converter.class);
        Mockito.when(mockConverter.convert(42, String.class)).thenReturn("FORTY_TWO");
        Mockito.when(mockConverter.convert(Boolean.TRUE, String.class)).thenReturn("YES");

        // Act – invoke the method under test
        String result = MapConversions.toString(source, mockConverter);

        // Assert – the result should contain the converted values in a map‑like format
        assertNotNull("Resulting string must not be null", result);
        // The exact format of MapConversions is not part of the public contract,
        // but we know it must contain the key/value pairs after conversion.
        assertThat(result, both(containsString("intKey=FORTY_TWO"))
                              .and(containsString("boolKey=YES")));

        // Verify that the converter was called exactly once for each entry
        Mockito.verify(mockConverter, Mockito.times(1)).convert(42, String.class);
        Mockito.verify(mockConverter, Mockito.times(1)).convert(Boolean.TRUE, String.class);
        Mockito.verifyNoMoreInteractions(mockConverter);
    }
}
