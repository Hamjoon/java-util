package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.DateConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import java.util.Date;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests the static {@code DateConversions.toDate(Object, Converter)} method.
 */
public class DateConversions_toDate_5_STest {

    @Test
    public void testToDate() {
        // Arrange: a dummy source object and a mock Converter that will be asked to convert it to Date
        Dummy dummy = new Dummy();
        Date expectedDate = new Date(123_456_789L); // deterministic epoch millis
        Converter converter = Mockito.mock(Converter.class);
        Mockito.when(converter.convert(dummy, Date.class)).thenReturn(expectedDate);

        // Act: invoke the method under test
        Date actualDate = DateConversions.toDate(dummy, converter);

        // Assert: the result is the Date supplied by the mock and the mock was invoked exactly once
        assertEquals("The returned Date should be the one provided by the mock Converter",
                     expectedDate, actualDate);
        Mockito.verify(converter, Mockito.times(1)).convert(dummy, Date.class);
    }

    /** Simple placeholder class used to force DateConversions to delegate to the Converter. */
    private static class Dummy { }
}
