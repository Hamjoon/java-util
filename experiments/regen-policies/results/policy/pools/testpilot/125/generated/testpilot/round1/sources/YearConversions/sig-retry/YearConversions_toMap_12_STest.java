package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactMap;
import com.cedarsoftware.util.convert.YearConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import org.mockito.Mockito;

import java.time.Year;
import java.util.Map;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class YearConversions_toMap_12_STest {

    @Test
    public void testToMap() {
        // Arrange: a Year instance and a dummy Converter (not used by YearConversions)
        Year year = Year.of(2023);
        Converter converter = Mockito.mock(Converter.class);
        // The converter is not expected to be called, but we stub it defensively.
        Mockito.when(converter.convert(Mockito.any(), Mockito.any())).thenReturn(null);

        // Act: invoke the method under test
        Map<?, ?> result = YearConversions.toMap(year, converter);

        // Assert: result is a non‑null CompactMap containing the expected entry
        assertNotNull("Resulting map should not be null", result);
        assertTrue("Resulting map should be a CompactMap", result instanceof CompactMap);
        // The YearConversions implementation stores the year under the key "year"
        assertThat("Map should contain the year value under key \"year\"",
                result, hasEntry("year", 2023));
    }
}
