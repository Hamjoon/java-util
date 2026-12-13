package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import org.mockito.Mockito;

import java.time.LocalTime;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class MapConversions_toLocalTime_27_STest {

    @Test
    public void testToLocalTimeFromMap() {
        // Arrange – a mock Converter that should never be invoked for the cases we test
        Converter converter = Mockito.mock(Converter.class);

        // 1. Input is a Map that represents a LocalTime – should be converted correctly
        Map<String, Object> timeMap = new HashMap<>();
        timeMap.put("hour", 13);
        timeMap.put("minute", 45);
        timeMap.put("second", 20);
        timeMap.put("nano", 0);

        LocalTime expected = LocalTime.of(13, 45, 20, 0);
        LocalTime actual = MapConversions.toLocalTime(timeMap, converter);
        assertEquals("Map representation should be converted to the correct LocalTime", expected, actual);

        // Verify that the mock Converter was never used – all conversions were handled internally
        Mockito.verifyNoMoreInteractions(converter);
    }
}
