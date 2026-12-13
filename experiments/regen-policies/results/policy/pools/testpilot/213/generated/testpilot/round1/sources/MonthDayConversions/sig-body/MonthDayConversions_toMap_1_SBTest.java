package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.MonthDayConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.time.MonthDay;
import java.util.Map;

import static org.junit.Assert.*;

public class MonthDayConversions_toMap_1_SBTest {

    @Test
    public void testToMap() throws Exception {
        // Arrange: create a MonthDay instance and a mock Converter (not used by the method)
        MonthDay monthDay = MonthDay.of(5, 15); // --05-15
        Converter converter = Mockito.mock(Converter.class);

        // Act: invoke the static conversion method
        Map<?, ?> result = MonthDayConversions.toMap(monthDay, converter);

        // Assert: the result map should contain exactly one entry with the proper key and value
        assertNotNull("Result map should not be null", result);
        assertEquals("Result map should contain exactly one entry", 1, result.size());

        // Retrieve the expected key name via reflection (the constant may be package‑private)
        Field keyField = MonthDayConversions.class.getDeclaredField("MONTH_DAY");
        keyField.setAccessible(true);
        String expectedKey = (String) keyField.get(null);

        assertTrue("Result map should contain the expected key", result.containsKey(expectedKey));
        assertEquals("Value should be the MonthDay string representation",
                monthDay.toString(), result.get(expectedKey));
    }
}
