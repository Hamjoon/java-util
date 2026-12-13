package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LocalDateConversions;
import com.cedarsoftware.util.CompactLinkedMap;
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
        // Arrange
        LocalDate date = LocalDate.of(2023, 5, 17);
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act
        Map<String, Object> result = LocalDateConversions.toMap(date, mockConverter);

        // Assert – normal conversion
        assertNotNull("Resulting map should not be null for a non‑null LocalDate", result);
        assertTrue("Resulting map should be a CompactLinkedMap",
                result instanceof CompactLinkedMap);
        assertThat(result, aMapWithSize(3));
        assertEquals(2023, result.get("year"));
        assertEquals(5, result.get("month"));
        assertEquals(17, result.get("day"));

        // Verify that the supplied converter is not used by this conversion routine
        Mockito.verifyZeroInteractions(mockConverter);

        // Act – null source
        Map<String, Object> nullResult = LocalDateConversions.toMap(null, mockConverter);

        // Assert – null handling
        assertNull("Result should be null when the source object is null", nullResult);
    }
}
