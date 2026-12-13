package com.cedarsoftware.util.convert;

import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.util.Date;

/**
 * Tests for {@link DateConversions#toString(Object, Converter)}.
 */
public class DateConversions_toString_19_SUTest {

    @Test
    public void testToString() {
        // ----- arrange -------------------------------------------------------
        // a deterministic Date instance
        Date epoch = new Date(0L);

        // mock the Converter – DateConversions should not delegate to it for Date objects
        Converter mockConverter = Mockito.mock(Converter.class);

        // ----- act -----------------------------------------------------------
        String actual = DateConversions.toString(epoch, mockConverter);

        // ----- assert --------------------------------------------------------
        // DateConversions formats dates with milliseconds, e.g. "1970-01-01T00:00:00.000Z"
        assertEquals("1970-01-01T00:00:00.000Z", actual);

        // the mock must not have been invoked at all
        Mockito.verifyNoInteractions(mockConverter);

        // also verify that a null source yields a null result (no conversion attempted)
        assertNull(DateConversions.toString(null, mockConverter));
        // and that the mock is still not called for the null case
        Mockito.verifyNoMoreInteractions(mockConverter);
    }
}
