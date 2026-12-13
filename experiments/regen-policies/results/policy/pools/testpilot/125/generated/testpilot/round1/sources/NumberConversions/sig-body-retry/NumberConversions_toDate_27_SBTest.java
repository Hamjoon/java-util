package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.NumberConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import java.util.Date;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

public class NumberConversions_toDate_27_SBTest {

    @Test
    public void testToDate() {
        // Arrange – a mock Converter that knows how to turn a String into a Long
        Converter converter = Mockito.mock(Converter.class);
        String numericString = "1234567890";
        Long expectedMillis = 1234567890L;
        Mockito.when(converter.convert(numericString, Long.class)).thenReturn(expectedMillis);

        // Act – convert the String to a Date
        Date fromString = NumberConversions.toDate(numericString, converter);

        // Assert – the Date reflects the mocked long value and the converter was used once
        assertThat(fromString, notNullValue());
        assertThat(fromString.getTime(), is(expectedMillis));
        Mockito.verify(converter, Mockito.times(1)).convert(numericString, Long.class);

        // -----------------------------------------------------------------
        // Act – convert an actual Date; the converter should not be consulted
        Date original = new Date(987654321L);
        Mockito.reset(converter); // clear previous interactions
        Date fromDate = NumberConversions.toDate(original, converter);

        // Assert – the returned Date is the same instant and no conversion occurred
        assertThat(fromDate.getTime(), is(original.getTime()));
        // Updated to the current Mockito API
        Mockito.verifyNoInteractions(converter);
    }
}
