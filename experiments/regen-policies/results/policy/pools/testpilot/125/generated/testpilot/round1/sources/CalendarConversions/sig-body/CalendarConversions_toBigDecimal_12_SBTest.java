package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CalendarConversions;
import com.cedarsoftware.util.convert.BigDecimalConversions;
import org.junit.Test;
import java.math.BigDecimal;
import java.util.Calendar;
import java.util.GregorianCalendar;
import java.util.TimeZone;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

/**
 * Tests for {@link CalendarConversions#toBigDecimal(Object, Converter)}.
 */
public class CalendarConversions_toBigDecimal_12_SBTest {

    @Test
    public void testToBigDecimal() {
        // Arrange – create a deterministic Calendar (UTC to avoid DST issues)
        Calendar cal = new GregorianCalendar(TimeZone.getTimeZone("UTC"));
        cal.set(2020, Calendar.JANUARY, 1, 12, 34, 56);
        cal.set(Calendar.MILLISECOND, 789);
        // Ensure the calendar is fully initialized
        cal.getTimeInMillis();

        // Mock a Converter – the method does not use it, but the signature requires it
        Converter mockConverter = Mockito.mock(Converter.class);

        // Expected value: epoch milliseconds divided by BigDecimalConversions.GRAND
        long epochMillis = cal.getTimeInMillis();
        BigDecimal expected = new BigDecimal(epochMillis).divide(BigDecimalConversions.GRAND);

        // Act – invoke the method under test
        BigDecimal actual = CalendarConversions.toBigDecimal(cal, mockConverter);

        // Assert – the result must match the expected BigDecimal exactly
        assertThat("The BigDecimal conversion should match the expected value",
                actual, is(equalTo(expected)));
    }
}
