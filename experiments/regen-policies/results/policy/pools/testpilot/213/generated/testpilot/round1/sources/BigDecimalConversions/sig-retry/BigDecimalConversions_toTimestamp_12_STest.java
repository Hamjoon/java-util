package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.BigDecimalConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import java.math.BigDecimal;
import java.sql.Timestamp;

/**
 * Tests for {@link BigDecimalConversions#toTimestamp(Object, Converter)}.
 */
public class BigDecimalConversions_toTimestamp_12_STest {

    @Test
    public void testToTimestamp() {
        // 1. Direct conversion from a BigDecimal (seconds since epoch, with fractional part)
        //    The library interprets a BigDecimal as seconds, not milliseconds.
        //    1622548800.123 seconds = 1622548800123 milliseconds = 2021‑06‑01 12:00:00.123 UTC
        BigDecimal bd = new BigDecimal("1622548800.123");
        Timestamp expected = new Timestamp(1622548800123L);
        Timestamp actual = BigDecimalConversions.toTimestamp(bd, null);
        assertEquals("Timestamp created from BigDecimal should match expected value", expected, actual);

        // 2. Delegation to a Converter when the source object is NOT a BigDecimal
        //    (e.g., a String representation of a date/time)
        String dateString = "2022-01-01 00:00:00.0";
        Timestamp delegatedResult = new Timestamp(1640995200000L); // 2022‑01‑01 00:00:00 UTC

        // Mock a Converter that will be called by the conversion method
        Converter mockConverter = Mockito.mock(Converter.class);
        // The library's Converter interface defines <T> T convert(Object from, Class<T> toClass)
        Mockito.when(mockConverter.convert(dateString, Timestamp.class)).thenReturn(delegatedResult);

        Timestamp delegatedActual = BigDecimalConversions.toTimestamp(dateString, mockConverter);
        assertEquals("When source is not a BigDecimal, the method should delegate to the Converter",
                     delegatedResult, delegatedActual);

        // Verify that the mock was invoked exactly once with the expected arguments
        Mockito.verify(mockConverter, Mockito.times(1))
               .convert(dateString, Timestamp.class);
    }
}
