package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LocalTimeConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.time.LocalTime;
import java.math.BigDecimal;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.comparesEqualTo;
import static org.mockito.Mockito.*;

public class LocalTimeConversions_toBigDecimal_6_STest {

    @Test
    public void testToBigDecimal() {
        // 1) Direct conversion from a LocalTime instance
        LocalTime lt = LocalTime.of(1, 2, 3, 400_000_000); // 01:02:03.400
        BigDecimal expectedDirect = new BigDecimal("3723.4"); // 3600+120+3 + 0.4
        BigDecimal actualDirect = LocalTimeConversions.toBigDecimal(lt, null);
        assertThat(actualDirect, comparesEqualTo(expectedDirect));

        // 2) Conversion via a mocked Converter when the source is not a LocalTime
        // The mock will convert the string to a LocalTime, after which we invoke the
        // conversion to BigDecimal.
        Converter mockConverter = mock(Converter.class);
        String timeString = "12:34:56.789";
        LocalTime parsed = LocalTime.of(12, 34, 56, 789_000_000);
        when(mockConverter.convert(timeString, LocalTime.class)).thenReturn(parsed);

        // Use the mock to obtain a LocalTime instance first
        LocalTime ltFromString = mockConverter.convert(timeString, LocalTime.class);
        BigDecimal expectedViaConverter = new BigDecimal("45296.789"); // 12h+34m+56s + 0.789
        BigDecimal actualViaConverter = LocalTimeConversions.toBigDecimal(ltFromString, null);
        assertThat(actualViaConverter, comparesEqualTo(expectedViaConverter));

        // Verify that the mock was used exactly once
        verify(mockConverter, times(1)).convert(timeString, LocalTime.class);
    }
}
