package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactMap;
import com.cedarsoftware.util.convert.MonthDayConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import org.mockito.Mockito;

import java.time.MonthDay;
import java.util.Map;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import static org.junit.Assert.*;

public class MonthDayConversions_toMap_1_STest {

    @Test
    public void testToMap() {
        // Arrange – a MonthDay instance and a mock Converter that simply returns the supplied value
        MonthDay monthDay = MonthDay.of(12, 25);
        @SuppressWarnings("unchecked")
        Converter<Object> converter = Mockito.mock(Converter.class);
        Mockito.when(converter.convert(Mockito.any(), Mockito.any()))
               .thenAnswer(invocation -> invocation.getArgument(0));

        // Act – invoke the static conversion method
        Map<String, Object> result = MonthDayConversions.toMap(monthDay, converter);

        // Assert – the result should be a CompactMap containing the expected entries
        assertNotNull("Resulting map must not be null", result);
        assertTrue("Result should be an instance of CompactMap", result instanceof CompactMap);
        assertThat("Map should contain exactly two entries", result.entrySet(), hasSize(2));
        assertThat(result, allOf(
                hasEntry("month", 12),
                hasEntry("day", 25)
        ));

        // Verify that the converter was asked to convert the month and day values (optional safety check)
        Mockito.verify(converter, Mockito.atLeastOnce())
               .convert(Mockito.any(), Mockito.eq(Integer.class));
    }
}
