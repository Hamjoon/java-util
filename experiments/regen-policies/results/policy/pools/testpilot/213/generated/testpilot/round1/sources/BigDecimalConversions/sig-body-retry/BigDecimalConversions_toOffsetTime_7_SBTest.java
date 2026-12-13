package com.cedarsoftware.util.convert;

import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import java.math.BigDecimal;
import java.time.*;

public class BigDecimalConversions_toOffsetTime_7_SBTest {

    @Test
    public void testToOffsetTime() {
        // Arrange – mock Converter and its Options to return a known ZoneId (UTC)
        // Use deep stubs so we can stub the chained call getOptions().getZoneId()
        Converter converterMock = Mockito.mock(Converter.class, Mockito.RETURNS_DEEP_STUBS);
        Mockito.when(converterMock.getOptions().getZoneId()).thenReturn(ZoneId.of("UTC"));

        // ---- Successful conversion -------------------------------------------------
        // 3661.123456789 seconds = 01:01:01.123456789 (UTC)
        BigDecimal goodValue = new BigDecimal("3661.123456789");
        OffsetTime result = BigDecimalConversions.toOffsetTime(goodValue, converterMock);

        OffsetTime expected = OffsetTime.of(1, 1, 1, 123_456_789, ZoneOffset.UTC);
        assertEquals("OffsetTime should be correctly calculated from BigDecimal seconds", expected, result);

        // ---- Failure conversion (negative value) ----------------------------------
        BigDecimal badValue = new BigDecimal("-5");
        try {
            BigDecimalConversions.toOffsetTime(badValue, converterMock);
            fail("Expected IllegalArgumentException for negative input value");
        } catch (IllegalArgumentException e) {
            // Verify that the exception message contains the offending value
            assertThat(e.getMessage(),
                    Matchers.containsString("Input value [-5]"));
        }
    }
}
