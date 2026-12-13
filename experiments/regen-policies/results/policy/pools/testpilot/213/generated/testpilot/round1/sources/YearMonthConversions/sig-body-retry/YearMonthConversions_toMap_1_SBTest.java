package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.time.YearMonth;
import java.util.Map;

import static org.mockito.Mockito.*;

public class YearMonthConversions_toMap_1_SBTest {

    @Test
    public void testToMap() {
        // Arrange: create a YearMonth instance and a mock Converter (not used by the method)
        YearMonth yearMonth = YearMonth.of(2023, 5);
        Converter mockConverter = mock(Converter.class);

        // Act: invoke the static toMap method
        Map<String, Object> result = YearMonthConversions.toMap(yearMonth, mockConverter);

        // Assert: verify the map contents
        assertNotNull("Resulting map should not be null", result);
        assertThat("Resulting map should contain exactly one entry", result.entrySet(), hasSize(1));

        // The key used by YearMonthConversions.toMap is the literal "yearMonth"
        String expectedKey = "yearMonth";

        assertTrue("Map should contain the yearMonth key", result.containsKey(expectedKey));
        assertEquals("Value should be the YearMonth string representation",
                yearMonth.toString(),
                result.get(expectedKey));
    }
}
