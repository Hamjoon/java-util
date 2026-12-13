package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.NumberConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.Calendar;
import java.util.Collections;
import java.util.Date;

/**
 * Tests for {@link NumberConversions#toCalendar(Object, Converter)}.
 */
public class NumberConversions_toCalendar_32_STest {

    @Test
    public void testToCalendar() {
        // -----------------------------------------------------------------
        // 1) Direct conversion from a supported type (Long → Calendar)
        // -----------------------------------------------------------------
        // create a mock Converter that will never be used for the Long conversion,
        // but must return a non‑null options map to avoid NPE inside NumberConversions
        @SuppressWarnings("unchecked")
        Converter mockConverter = Mockito.mock(Converter.class);
        Mockito.when(mockConverter.getOptions()).thenReturn(Collections.emptyMap());

        long now = System.currentTimeMillis();
        Calendar fromLong = NumberConversions.toCalendar(now, mockConverter);
        assertNotNull("Conversion from Long should not return null", fromLong);
        assertEquals("Calendar time should match the supplied epoch millis",
                now, fromLong.getTimeInMillis());

        // -----------------------------------------------------------------
        // 2) Conversion via a supplied Converter for an unsupported type
        // -----------------------------------------------------------------
        // a dummy source object that NumberConversions does not know how to handle
        Object dummy = new Object();

        // the Calendar we expect the mock Converter to return
        Calendar expected = Calendar.getInstance();
        expected.setTimeInMillis(123456789L);
        expected.set(Calendar.MILLISECOND, 0); // normalise for comparison

        // configure the same mock to return the expected Calendar when asked
        Mockito.when(mockConverter.convert(Mockito.eq(dummy), Mockito.eq(Calendar.class)))
               .thenReturn(expected);

        // invoke the method under test with the same mock
        Calendar fromConverter = NumberConversions.toCalendar(dummy, mockConverter);

        // verify that the mock was actually used
        Mockito.verify(mockConverter, Mockito.times(1))
               .convert(Mockito.eq(dummy), Mockito.eq(Calendar.class));

        // assert that the Calendar returned is exactly the one supplied by the mock
        assertSame("The Calendar returned should be the one provided by the Converter",
                expected, fromConverter);
        // also check that the time values match (defensive)
        assertEquals("Returned Calendar should have the expected time",
                expected.getTimeInMillis(), fromConverter.getTimeInMillis());
    }
}
