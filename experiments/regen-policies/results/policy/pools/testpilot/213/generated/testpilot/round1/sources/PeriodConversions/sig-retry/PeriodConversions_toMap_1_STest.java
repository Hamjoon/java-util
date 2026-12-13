package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.PeriodConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import java.time.Period;
import java.util.Map;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.mockito.Mockito.*;

public class PeriodConversions_toMap_1_STest {

    @Test
    public void testToMap() {
        // Arrange: create a Period instance and a mock Converter
        Period period = Period.of(1, 2, 3); // 1 year, 2 months, 3 days
        Converter mockConverter = mock(Converter.class);

        // Act: invoke the method under test
        Map<String, Object> result = PeriodConversions.toMap(period, mockConverter);

        // Assert: the map contains the expected single entry
        assertNotNull("Resulting map should not be null", result);
        assertThat("Map should contain exactly one entry", result.entrySet(), hasSize(1));
        // The implementation returns a map with a single entry whose key is "value"
        // and whose value is the ISO‑8601 string representation of the Period.
        assertThat(result, hasEntry("value", (Object) period.toString()));

        // Verify that the supplied Converter was not used (PeriodConversions should not delegate)
        verifyNoInteractions(mockConverter);
    }
}
