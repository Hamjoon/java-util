package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.DateConversions;
import com.cedarsoftware.util.convert.BigDecimalConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Date;
import org.mockito.Mockito;

public class DateConversions_toBigDecimal_8_SBTest {

    @Test
    public void testToBigDecimal() {
        // Arrange: a known date and a mock Converter (not used by the method)
        Date date = new Date(1_234_567_890_123L);
        Converter mockConverter = Mockito.mock(Converter.class);

        // Expected result: epoch millis divided by BigDecimalConversions.GRAND,
        // truncated to 9 decimal places (RoundingMode.DOWN)
        BigDecimal expected = new BigDecimal(date.getTime())
                .divide(BigDecimalConversions.GRAND, 9, RoundingMode.DOWN);

        // Act: invoke the method under test
        BigDecimal actual = DateConversions.toBigDecimal(date, mockConverter);

        // Assert: the conversion matches the expected value
        assertEquals("BigDecimal conversion of Date is incorrect", expected, actual);

        // Additional check: passing a non‑Date object should result in a ClassCastException
        try {
            DateConversions.toBigDecimal("not a date", mockConverter);
            fail("Expected ClassCastException when converting a non‑Date object");
        } catch (ClassCastException ignored) {
            // Expected path – test passes
        }
    }
}
