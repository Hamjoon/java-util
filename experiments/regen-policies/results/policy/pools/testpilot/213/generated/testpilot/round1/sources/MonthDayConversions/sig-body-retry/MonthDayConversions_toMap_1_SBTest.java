package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.MonthDayConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import org.mockito.Mockito;

import java.time.MonthDay;
import java.util.Map;

import static org.junit.Assert.*;

public class MonthDayConversions_toMap_1_SBTest {

    @Test
    public void testToMap() {
        // Arrange: create a MonthDay instance and a mock Converter (the method does not use it)
        MonthDay monthDay = MonthDay.of(5, 15); // --05-15
        Converter converter = Mockito.mock(Converter.class);

        // Act: invoke the static conversion method
        Map<?, ?> result = MonthDayConversions.toMap(monthDay, converter);

        // Assert: the result map should contain exactly one entry with the proper key and value
        assertNotNull("Result map should not be null", result);
        assertEquals("Result map should contain exactly one entry", 1, result.size());

        // Retrieve the sole key from the map (the actual constant name is not needed)
        Object key = result.keySet().iterator().next();
        assertNotNull("The map key should not be null", key);
        assertTrue("The map key should be a String", key instanceof String);

        // Verify that the value matches the MonthDay's string representation
        assertEquals("Value should be the MonthDay string representation",
                monthDay.toString(), result.get(key));
    }
}
