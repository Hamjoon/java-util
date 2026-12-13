package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LocalDateConversions;
import com.cedarsoftware.util.convert.MapConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.time.LocalDate;
import java.util.Map;

/**
 * Tests for {@link LocalDateConversions#toMap(Object, Converter)}.
 */
public class LocalDateConversions_toMap_18_SBTest {

    @Test
    public void testToMap() {
        // Arrange: a known LocalDate instance and a dummy Converter (not used by the method)
        LocalDate date = LocalDate.of(2023, 5, 17);
        Converter dummyConverter = Mockito.mock(Converter.class);

        // Act: invoke the static conversion method
        Map<String, Object> result = LocalDateConversions.toMap(date, dummyConverter);

        // Assert: result map is not null and contains exactly the expected entry
        assertNotNull("Resulting map should not be null", result);
        assertEquals("Resulting map should contain exactly one entry", 1, result.size());

        // Verify the key and value
        assertTrue("Resulting map should contain the LOCAL_DATE key",
                result.containsKey(MapConversions.LOCAL_DATE));
        assertEquals("Value should be the ISO‑8601 string representation of the LocalDate",
                date.toString(),
                result.get(MapConversions.LOCAL_DATE));

        // Additional Hamcrest style assertion for readability
        assertThat(result, Matchers.hasEntry(MapConversions.LOCAL_DATE, date.toString()));
    }
}
