package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactLinkedMap;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.TimeZone;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

public class MapConversions_toTimeZone_21_STest {

    @Test
    public void testToTimeZoneFromMap() {
        // Arrange – create a mock Converter that knows how to turn a String into a TimeZone
        Converter mockConverter = mock(Converter.class);
        when(mockConverter.convert(anyString(), eq(TimeZone.class))).thenAnswer(invocation -> {
            String id = invocation.getArgument(0);
            return TimeZone.getTimeZone(id);
        });

        // 1. Map with an "id" entry – the method should extract the id and convert it
        CompactLinkedMap map = new CompactLinkedMap();
        map.put("id", "America/Los_Angeles");
        TimeZone tzFromMap = MapConversions.toTimeZone(map, mockConverter);
        assertEquals(TimeZone.getTimeZone("America/Los_Angeles"), tzFromMap);

        // Verify that the mock converter was invoked exactly once with the expected id
        verify(mockConverter, times(1)).convert(eq("America/Los_Angeles"), eq(TimeZone.class));
        verifyNoMoreInteractions(mockConverter);
    }
}
