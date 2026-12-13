package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactLinkedMap;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.Calendar;
import java.util.TimeZone;

import static org.junit.Assert.*;

public class MapConversions_toCalendar_22_SBTest {

    @Test
    public void testToCalendar() {
        // Arrange – a map that contains only the EPOCH_MILLIS entry
        long epochMillis = 1_622_548_800_000L; // 2021‑06‑01T00:00:00Z
        Calendar expectedCalendar = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        expectedCalendar.setTimeInMillis(epochMillis);

        Converter mockConverter = Mockito.mock(Converter.class);
        Mockito.when(mockConverter.convert(epochMillis, Calendar.class)).thenReturn(expectedCalendar);

        CompactLinkedMap map = new CompactLinkedMap();
        map.put(MapConversions.EPOCH_MILLIS, epochMillis);

        // Act
        Calendar actual = MapConversions.toCalendar(map, mockConverter);

        // Assert – the returned Calendar is exactly the one supplied by the mock
        assertSame("The Calendar returned should be the one produced by the Converter", expectedCalendar, actual);
        // Verify that the converter was used only for the epoch‑millis conversion
        Mockito.verify(mockConverter, Mockito.times(1)).convert(epochMillis, Calendar.class);
        Mockito.verifyNoMoreInteractions(mockConverter);
    }
}
