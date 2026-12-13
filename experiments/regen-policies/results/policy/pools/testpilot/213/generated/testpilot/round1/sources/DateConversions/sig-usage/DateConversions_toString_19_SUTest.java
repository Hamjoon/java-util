package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.DateConversions;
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

        // mock the Converter that DateConversions delegates to
        Converter mockConverter = Mockito.mock(Converter.class);
        // when the mock is asked to convert the Date to a String, return a known value
        Mockito.when(mockConverter.convert(Mockito.eq(epoch), Mockito.eq(String.class)))
               .thenReturn("1970-01-01T00:00:00Z");

        // ----- act -----------------------------------------------------------
        String actual = DateConversions.toString(epoch, mockConverter);

        // ----- assert --------------------------------------------------------
        // the returned string must be the one supplied by the mock
        assertEquals("1970-01-01T00:00:00Z", actual);
        // the mock must have been invoked exactly once with the expected arguments
        Mockito.verify(mockConverter, Mockito.times(1)).convert(epoch, String.class);

        // also verify that a null source yields a null result (no conversion attempted)
        assertNull(DateConversions.toString(null, mockConverter));
        // and that the mock is not called for the null case
        Mockito.verifyNoMoreInteractions(mockConverter);
    }
}
