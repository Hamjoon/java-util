package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.InstantConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.time.Instant;
import java.util.Date;

/**
 * Tests for {@link InstantConversions#toDate(Object, Converter)}.
 */
public class InstantConversions_toDate_9_STest {

    @Test
    public void testToDate() {
        // ------------------------------------------------------------
        // 1. Direct conversion from java.time.Instant – the Converter
        //    should NOT be consulted and the resulting Date must match
        //    the instant's epoch milliseconds.
        // ------------------------------------------------------------
        Instant instant = Instant.ofEpochMilli(123_456_789L);
        Converter mockConverter = Mockito.mock(Converter.class);

        Date dateFromInstant = InstantConversions.toDate(instant, mockConverter);
        assertNotNull("Resulting Date should not be null", dateFromInstant);
        assertEquals("Date should represent the same epoch millis as the Instant",
                     instant.toEpochMilli(),
                     dateFromInstant.getTime());

        // No interaction with the mock converter for a known Instant type.
        Mockito.verifyZeroInteractions(mockConverter);

        // ------------------------------------------------------------
        // 2. Conversion of an unknown type – the method must delegate to
        //    the supplied Converter. We verify that the delegate is called
        //    exactly once and that its return value is propagated.
        // ------------------------------------------------------------
        Object unknown = new Object();
        Date expected = new Date(987_654_321L);
        Mockito.when(mockConverter.convert(Mockito.eq(unknown), Mockito.eq(Date.class)))
               .thenReturn(expected);

        Date result = InstantConversions.toDate(unknown, mockConverter);
        assertSame("The Date returned should be the one supplied by the Converter",
                   expected,
                   result);

        // Verify that the converter was invoked exactly once with the correct arguments.
        Mockito.verify(mockConverter, Mockito.times(1))
               .convert(unknown, Date.class);
    }
}
