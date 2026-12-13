package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactLinkedMap;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.time.Duration;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

public class MapConversions_toDuration_31_SBTest {

    @Test
    public void testToDuration() throws Exception {
        // --------------------------------------------------------------------
        // Arrange – obtain the internal key names used by MapConversions via reflection
        // --------------------------------------------------------------------
        Field secondsField = MapConversions.class.getDeclaredField("SECONDS");
        secondsField.setAccessible(true);
        String SECONDS = (String) secondsField.get(null);

        Field nanosField = MapConversions.class.getDeclaredField("NANOS");
        nanosField.setAccessible(true);
        String NANOS = (String) nanosField.get(null);

        // --------------------------------------------------------------------
        // Create a map that contains the required keys
        // --------------------------------------------------------------------
        CompactLinkedMap<String, Object> map = new CompactLinkedMap<>();
        long expectedSeconds = 12345L;
        int expectedNanos = 678_000_000; // 0.678 seconds
        map.put(SECONDS, "ignoredByMock"); // value type does not matter – mock will supply conversion
        map.put(NANOS, "alsoIgnored");

        // --------------------------------------------------------------------
        // Mock a Converter that will be used by MapConversions.toDuration
        // --------------------------------------------------------------------
        Converter mockConverter = Mockito.mock(Converter.class);
        // The method under test will ask the converter to convert the SECONDS entry to long
        when(mockConverter.convert(eq(map.get(SECONDS)), eq(long.class))).thenReturn(expectedSeconds);
        // and the NANOS entry to int
        when(mockConverter.convert(eq(map.get(NANOS)), eq(int.class))).thenReturn(expectedNanos);

        // --------------------------------------------------------------------
        // Act – invoke the static method under test
        // --------------------------------------------------------------------
        Duration result = MapConversions.toDuration(map, mockConverter);

        // --------------------------------------------------------------------
        // Assert – verify the result and interaction with the mock
        // --------------------------------------------------------------------
        Duration expected = Duration.ofSeconds(expectedSeconds, expectedNanos);
        assertEquals("Duration should be built from the supplied seconds and nanos", expected, result);

        // Verify that the converter was called exactly as we expect
        verify(mockConverter, times(1)).convert(eq(map.get(SECONDS)), eq(long.class));
        verify(mockConverter, times(1)).convert(eq(map.get(NANOS)), eq(int.class));
        verifyNoMoreInteractions(mockConverter);
    }
}
