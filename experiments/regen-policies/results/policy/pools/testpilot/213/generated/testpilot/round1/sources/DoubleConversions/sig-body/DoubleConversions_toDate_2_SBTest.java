package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.DoubleConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Date;
import org.mockito.Mockito;

public class DoubleConversions_toDate_2_SBTest {

    @Test
    public void testToDate() {
        // Arrange: a Double representing seconds since epoch
        Double seconds = 12345.678;
        Date expected = new Date((long) (seconds * 1000));

        // The Converter argument is not used by the method, but we provide a mock to satisfy the signature
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act: invoke the method under test
        Date actual = DoubleConversions.toDate(seconds, mockConverter);

        // Assert: the returned Date should match the expected value
        assertEquals("The Date returned by toDate should be seconds * 1000 milliseconds", expected, actual);
    }
}
