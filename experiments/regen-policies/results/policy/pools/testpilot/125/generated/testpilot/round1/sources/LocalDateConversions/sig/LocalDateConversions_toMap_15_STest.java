package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LocalDateConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import java.time.LocalDate;
import java.util.Map;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

/**
 * Tests for {@link LocalDateConversions#toMap(Object, Converter)}.
 */
public class LocalDateConversions_toMap_15_STest {

    @Test
    public void testToMap() {
        // Arrange: a known LocalDate instance and a mock Converter (not used by the method)
        LocalDate date = LocalDate.of(2023, 5, 17);
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act: convert the LocalDate to a Map
        Map<String, Object> result = LocalDateConversions.toMap(date, mockConverter);

        // Assert: the result map contains the expected keys and values
        assertNotNull("Resulting map must not be null", result);
        assertThat("Result should be a Map", result, instanceOf(Map.class));
        assertEquals("Map should contain exactly three entries", 3, result.size());

        assertThat("Year entry must be present and correct",
                result, hasEntry("year", (Object) 2023));
        assertThat("Month entry must be present and correct",
                result, hasEntry("month", (Object) 5));
        assertThat("Day entry must be present and correct",
                result, hasEntry("day", (Object) 17));

        // Verify that the Converter mock was not interacted with (method should not need it)
        Mockito.verifyZeroInteractions(mockConverter);
    }
}
