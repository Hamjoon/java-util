package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.DateConversions;
import com.cedarsoftware.util.convert.BigDecimalConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Date;
import java.math.BigDecimal;
import java.math.RoundingMode;
import org.mockito.Mockito;

public class DateConversions_toBigDecimal_8_SBTest {

    @Test
    public void testToBigDecimal() {
        // Arrange: a known epoch millisecond value
        long epochMillis = 1_234_567_890_123L;
        Date date = new Date(epochMillis);
        Converter converter = Mockito.mock(Converter.class); // not used by the method

        // Act: invoke the method under test
        BigDecimal actual = DateConversions.toBigDecimal(date, converter);

        // Assert: compute the expected value using the same formula as the implementation
        BigDecimal expected = new BigDecimal(epochMillis)
                .divide(BigDecimalConversions.GRAND, 9, RoundingMode.DOWN);

        assertEquals("BigDecimal conversion does not match expected value", expected, actual);
        // Additionally verify scale is exactly 9 as per the implementation
        assertEquals("Scale should be 9", 9, actual.scale());
    }
}
