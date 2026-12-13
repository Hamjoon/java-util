package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactLinkedMap;
import org.junit.Test;
import java.sql.Timestamp;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class MapConversions_toTimestamp_20_SBTest {

    @Test
    public void testToTimestamp() {
        // Arrange – create a map that contains epochMillis and nanos
        CompactLinkedMap<String, Object> map = new CompactLinkedMap<>();
        long epochMillis = 1_622_548_800_000L; // 2021‑06‑01 00:00:00 UTC
        int nanos = 123_456_789;
        map.put("epochMillis", epochMillis);
        map.put("nanos", nanos);

        // Mock a Converter that simply returns the supplied value when asked to convert
        Converter converter = mock(Converter.class);
        when(converter.convert(epochMillis, long.class)).thenReturn(epochMillis);
        when(converter.convert(nanos, int.class)).thenReturn(nanos);

        // Act – invoke the method under test
        Timestamp ts = MapConversions.toTimestamp(map, converter);

        // Assert – verify the Timestamp reflects the map values
        assertNotNull("Timestamp should not be null", ts);
        assertEquals("Timestamp epoch millis mismatch", epochMillis, ts.getTime());
        assertEquals("Timestamp nanos mismatch", nanos, ts.getNanos());

        // Verify that the converter was called exactly as expected
        verify(converter).convert(epochMillis, long.class);
        verify(converter).convert(nanos, int.class);
        verifyNoMoreInteractions(converter);
    }
}
