package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.YearMonthConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import java.time.YearMonth;
import java.util.Map;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

public class YearMonthConversions_toMap_1_STest {

    @Test
    public void testToMap() {
        // Arrange: a YearMonth instance and a mock Converter that simply returns the supplied value
        YearMonth ym = YearMonth.of(2023, 5);
        Converter converter = Mockito.mock(Converter.class);
        Mockito.when(converter.convert(Mockito.any(), Mockito.any()))
               .thenAnswer(invocation -> invocation.getArgument(0));

        // Act: invoke the static toMap method
        Map<?,?> result = YearMonthConversions.toMap(ym, converter);

        // Assert: the result map should contain the expected year and month entries
        assertNotNull("Resulting map should not be null", result);
        assertThat("Map should have exactly two entries", result.entrySet(), hasSize(2));
        assertThat("Map should contain key 'year'", result, hasKey("year"));
        assertThat("Map should contain key 'month'", result, hasKey("month"));
        assertThat("Year value should be 2023", result.get("year"), is(2023));
        assertThat("Month value should be 5", result.get("month"), is(5));
    }
}
