package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.MapConversions;
import com.cedarsoftware.util.convert.Converter;
import java.time.MonthDay;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link MapConversions#toMonthDay(Object, Converter)}.
 */
public class MapConversions_toMonthDay_33_STest {

    @Test
    public void testToMonthDay() {
        // Arrange – create a mock Converter that knows how to turn the test string into a MonthDay
        Converter converter = Mockito.mock(Converter.class);
        MonthDay expected = MonthDay.of(12, 25); // December 25th

        // The MapConversions implementation is expected to delegate to Converter.convert(...)
        Mockito.when(converter.convert("--12-25", MonthDay.class)).thenReturn(expected);

        // Act – invoke the method under test
        MonthDay actual = MapConversions.toMonthDay("--12-25", converter);

        // Assert – the result should be the MonthDay we configured the mock to return
        assertEquals("The MonthDay returned by toMonthDay should match the expected value", expected, actual);

        // Verify – ensure the converter was called exactly as we expect
        Mockito.verify(converter, Mockito.times(1)).convert("--12-25", MonthDay.class);
    }
}
