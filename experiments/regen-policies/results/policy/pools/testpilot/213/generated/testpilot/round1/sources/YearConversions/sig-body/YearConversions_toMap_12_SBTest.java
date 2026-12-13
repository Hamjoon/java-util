package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.YearConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import java.time.Year;
import java.util.Map;
import java.util.LinkedHashMap;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class YearConversions_toMap_12_SBTest {

    @Test
    public void testToMap() {
        // Arrange: create a Year instance and a dummy Converter (not used by the method)
        Year year = Year.of(2023);
        Converter dummyConverter = Mockito.mock(Converter.class);

        // Act: invoke the static toMap method
        Map<?, ?> result = YearConversions.toMap(year, dummyConverter);

        // Assert: result should be a LinkedHashMap with a single entry YEAR -> 2023
        assertNotNull("Resulting map must not be null", result);
        assertTrue("Resulting map should be a LinkedHashMap",
                result instanceof LinkedHashMap);

        // Verify map size
        assertEquals("Map should contain exactly one entry", 1, result.size());

        // Verify the key and value
        Object expectedKey = YearConversions.YEAR; // the constant key used by YearConversions
        assertThat("Map should contain the expected key",
                result.keySet(), contains(expectedKey));

        assertThat("Map should contain the expected entry",
                result, hasEntry(expectedKey, year.getValue()));
    }
}
