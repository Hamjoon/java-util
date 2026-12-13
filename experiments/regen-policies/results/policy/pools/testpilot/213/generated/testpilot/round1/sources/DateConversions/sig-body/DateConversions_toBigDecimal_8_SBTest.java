package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.DateConversions;
import com.cedarsoftware.util.convert.BigDecimalConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Date;

/**
 * Tests for {@link DateConversions#toBigDecimal(Object, Converter)}.
 */
public class DateConversions_toBigDecimal_8_SBTest {

    @Test
    public void testToBigDecimal() {
        // Arrange: a known date (epoch milliseconds) and a dummy converter
        long epochMillis = 1_234_567_890L;               // 2009‑02‑13T23:31:30.890Z
        Date date = new Date(epochMillis);
        Converter dummyConverter = Mockito.mock(Converter.class);

        // Expected result: epochMillis divided by BigDecimalConversions.GRAND,
        // with scale 9 and RoundingMode.DOWN (as the implementation does)
        BigDecimal expected = new BigDecimal(epochMillis)
                .divide(BigDecimalConversions.GRAND, 9, RoundingMode.DOWN);

        // Act: invoke the method under test
        BigDecimal actual = DateConversions.toBigDecimal(date, dummyConverter);

        // Assert: the actual value matches the expected value exactly
        assertEquals("BigDecimal conversion of Date is incorrect", expected, actual);
        // Additionally, verify the value is a proper decimal representation of seconds
        assertThat(actual, Matchers.comparesEqualTo(expected));
    }
}
