package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.time.LocalTime;
import java.util.HashMap;
import java.util.Map;

public class MapConversions_toLocalTime_27_SBTest {

    @Test
    public void testToLocalTime() {
        // Arrange: a mock Converter (not used for plain Map input)
        Converter mockConverter = Mockito.mock(Converter.class);
        Map<String, Integer> timeMap = new HashMap<>();
        timeMap.put("hour", 12);
        timeMap.put("minute", 34);
        timeMap.put("second", 56);

        // Act: invoke the method under test
        LocalTime result = MapConversions.toLocalTime(timeMap, mockConverter);

        // Assert: the result should be the expected LocalTime instance
        assertEquals(LocalTime.of(12, 34, 56), result);
    }
}
