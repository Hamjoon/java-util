package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactLinkedMap;
import org.junit.Test;
import java.time.YearMonth;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import static org.mockito.Mockito.*;

public class MapConversions_toYearMonth_34_SBTest {

    @Test
    public void testToYearMonth() {
        // Arrange: create a map with YEAR and MONTH entries
        CompactLinkedMap map = new CompactLinkedMap();
        map.put(MapConversions.YEAR, "2023");
        map.put(MapConversions.MONTH, "5");

        // Mock a Converter that will convert the string values to ints
        Converter converter = mock(Converter.class);
        when(converter.convert("2023", int.class)).thenReturn(2023);
        when(converter.convert("5", int.class)).thenReturn(5);

        // Act: invoke the method under test
        YearMonth result = MapConversions.toYearMonth(map, converter);

        // Assert: verify the result is the expected YearMonth
        assertThat(result, is(YearMonth.of(2023, 5)));

        // Verify that the converter was called exactly as expected
        verify(converter, times(1)).convert("2023", int.class);
        verify(converter, times(1)).convert("5", int.class);
        verifyNoMoreInteractions(converter);
    }
}
