package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactMap;
import java.time.Year;
import java.util.Map;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

/**
 * Tests for {@link MapConversions#toYear(Object, Converter)}.
 */
public class MapConversions_toYear_38_SBTest {

    @Test
    public void testToYear() {
        // Arrange: create a map that contains the YEAR key with an integer value.
        Map<String, Object> source = new CompactMap<>();
        source.put("year", 2023);

        // Mock a Converter that knows how to turn the integer into a Year.
        Converter mockConverter = Mockito.mock(Converter.class);
        Year expectedYear = Year.of(2023);
        Mockito.when(mockConverter.convert(2023, Year.class)).thenReturn(expectedYear);

        // Act: invoke the method under test.
        Year result = MapConversions.toYear(source, mockConverter);

        // Assert: the result should be the Year produced by the mock converter.
        assertThat(result, is(expectedYear));

        // Verify that the converter was called exactly once with the expected arguments.
        Mockito.verify(mockConverter, Mockito.times(1)).convert(2023, Year.class);
        Mockito.verifyNoMoreInteractions(mockConverter);
    }
}
