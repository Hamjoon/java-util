package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import org.mockito.Mockito;

import java.sql.Timestamp;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.assertEquals;

/**
 * Tests for {@link MapConversions#toTimestamp(Object, Converter)}.
 */
public class MapConversions_toTimestamp_22_SBTest {

    @Test
    public void testToTimestamp() {
        // Arrange – a map that contains a timestamp value under the expected key.
        long epochMillis = 1_622_548_800_000L; // 2021‑06‑01 00:00:00 UTC
        Map<String, Object> source = new HashMap<>();
        source.put("timestamp", epochMillis);   // the key used by MapConversions (TIMESTAMP_KEYS)

        // Mock a Converter that knows how to turn a Long into a java.sql.Timestamp.
        Converter converter = Mockito.mock(Converter.class);
        Timestamp expected = new Timestamp(epochMillis);
        Mockito.when(converter.convert(epochMillis, Timestamp.class)).thenReturn(expected);

        // Act – invoke the method under test.
        Timestamp actual = MapConversions.toTimestamp(source, converter);

        // Assert – the returned Timestamp must be the one produced by the mock Converter.
        assertEquals("The Timestamp returned by toTimestamp should match the mock conversion result",
                     expected, actual);

        // Verify that the converter was asked exactly once for the conversion.
        Mockito.verify(converter, Mockito.times(1)).convert(epochMillis, Timestamp.class);
        Mockito.verifyNoMoreInteractions(converter);
    }
}
