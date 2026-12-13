package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.BigDecimalConversions;
import org.junit.Test;
import org.mockito.Mockito;

import java.math.BigDecimal;
import java.util.Calendar;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class BigDecimalConversions_toCalendar_1_STest {

    @Test
    public void testToCalendar() {
        // Arrange: a BigDecimal representing a known epoch‑millis value
        BigDecimal epochMillis = new BigDecimal("1622505600000"); // 2021‑06‑01T00:00:00Z
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act: invoke the method under test
        Calendar result = BigDecimalConversions.toCalendar(epochMillis, mockConverter);

        // Assert: the conversion yields a Calendar with the expected instant
        assertNotNull("Resulting Calendar should not be null", result);
        assertEquals("Calendar time should match the BigDecimal value",
                epochMillis.longValue(), result.getTimeInMillis());

        // Verify that the supplied Converter was *not* used for this conversion path
        verifyNoInteractions(mockConverter);
    }
}
