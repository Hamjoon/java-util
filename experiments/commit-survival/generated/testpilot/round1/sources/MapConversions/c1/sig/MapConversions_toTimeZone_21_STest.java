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
    public void testToTimeZone() {
        // Arrange – create a mock Converter that knows how to turn a String into a TimeZone
        Converter mockConverter = mock(Converter.class);
        when(mockConverter.convert(anyString(), eq(TimeZone.class))).thenAnswer(invocation -> {
            String id = invocation.getArgument(0);
            return TimeZone.getTimeZone(id);
        });
        // also let it return the argument unchanged when the argument is already a TimeZone
        when(mockConverter.convert(any(TimeZone.class), eq(TimeZone.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // 1. Direct String conversion
        TimeZone tzFromString = MapConversions.toTimeZone("UTC", mockConverter);
        assertEquals(TimeZone.getTimeZone("UTC"), tzFromString);

        // 2. Passing an existing TimeZone instance should return the same instance
        TimeZone original = TimeZone.getTimeZone("America/New_York");
        TimeZone tzFromInstance = MapConversions.toTimeZone(original, mockConverter);
        assertSame(original, tzFromInstance);

        // 3. Map with an "id" entry – the method should extract the id and convert it
        CompactLinkedMap map = new CompactLinkedMap();
        map.put("id", "America/Los_Angeles");
        TimeZone tzFromMap = MapConversions.toTimeZone(map, mockConverter);
        assertEquals(TimeZone.getTimeZone("America/Los_Angeles"), tzFromMap);

        // Verify that the mock converter was invoked as expected
        verify(mockConverter, times(1)).convert(eq("UTC"), eq(TimeZone.class));
        verify(mockConverter, times(1)).convert(eq(original), eq(TimeZone.class));
        verify(mockConverter, times(1)).convert(eq("America/Los_Angeles"), eq(TimeZone.class));
    }
}
