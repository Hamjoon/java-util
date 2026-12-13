package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.StringConversions;
import com.cedarsoftware.util.convert.Converter;
import java.util.Date;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link StringConversions#toDate(Object, Converter)}.
 */
public class StringConversions_toDate_24_STest {

    @Test
    public void testToDate() {
        // 1. Null source should return null (converter is irrelevant)
        assertNull("Null source must produce null", StringConversions.toDate(null, null));

        // 2. When the source is already a java.util.Date the method must return it unchanged
        //    and must not invoke the supplied converter.
        Date now = new Date();
        Converter converterNeverCalled = Mockito.mock(Converter.class);
        Date returned = StringConversions.toDate(now, converterNeverCalled);
        assertSame("When source is a Date the same instance must be returned", now, returned);
        // verify that the converter was never used
        Mockito.verifyNoInteractions(converterNeverCalled);

        // 3. For a non‑Date source the method must delegate to the supplied Converter.
        //    The mock Converter is programmed to return a known Date instance.
        Converter mockConverter = Mockito.mock(Converter.class);
        Date expected = new Date(123456789L);
        Mockito.when(mockConverter.convert(Mockito.any(), Mockito.eq(Date.class))).thenReturn(expected);

        Object nonDateSource = "2020-01-01";   // any non‑Date object
        Date actual = StringConversions.toDate(nonDateSource, mockConverter);

        assertSame("Converter's result must be returned", expected, actual);
        Mockito.verify(mockConverter, Mockito.times(1))
               .convert(nonDateSource, Date.class);
    }
}
