package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.BigIntegerConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.util.Calendar;
import java.math.BigInteger;

/**
 * Tests for {@link BigIntegerConversions#toCalendar(Object, Converter)}.
 */
public class BigIntegerConversions_toCalendar_6_STest {

    @Test
    public void testToCalendar() {
        // 1. Convert a zero‑epoch BigInteger – should yield a Calendar at 1970‑01‑01T00:00:00Z
        BigInteger epoch = BigInteger.valueOf(0L);
        Calendar calEpoch = BigIntegerConversions.toCalendar(epoch, null);
        assertNotNull("Calendar should not be null for epoch conversion", calEpoch);
        assertEquals("Calendar time should match epoch milliseconds", 0L, calEpoch.getTimeInMillis());

        // 2. Convert a known timestamp (2021‑01‑01T00:00:00.123Z)
        long knownMillis = 1609459200123L;
        BigInteger known = BigInteger.valueOf(knownMillis);
        Calendar calKnown = BigIntegerConversions.toCalendar(known, null);
        assertNotNull("Calendar should not be null for known timestamp conversion", calKnown);
        assertEquals("Calendar time should match the supplied milliseconds",
                     knownMillis, calKnown.getTimeInMillis());

        // 3. Ensure the supplied Converter is not used for this conversion path
        Converter mockConverter = Mockito.mock(Converter.class);
        Calendar calWithMock = BigIntegerConversions.toCalendar(known, mockConverter);
        assertNotNull("Calendar should still be produced when a Converter is supplied", calWithMock);
        assertEquals("Resulting Calendar must still reflect the original milliseconds",
                     knownMillis, calWithMock.getTimeInMillis());
        // No interaction with the mock should have occurred
        Mockito.verifyZeroInteractions(mockConverter);
    }
}
