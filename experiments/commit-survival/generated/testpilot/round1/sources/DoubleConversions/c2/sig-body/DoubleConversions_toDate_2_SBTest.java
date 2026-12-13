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
        // Arrange – a known number of seconds and a mock Converter (not used by the method)
        Double seconds = 12345.678;
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act – convert the double to a Date
        Date result = DoubleConversions.toDate(seconds, mockConverter);

        // Assert – the Date should represent seconds * 1000 milliseconds
        Date expected = new Date((long) (seconds * 1000));
        assertEquals("Date conversion from double seconds is incorrect", expected, result);

        // Verify that the Converter was never interacted with (method does not use it)
        Mockito.verifyZeroInteractions(mockConverter);

        // Negative test – passing a non‑Double should throw ClassCastException
        try {
            DoubleConversions.toDate("not a double", mockConverter);
            fail("Expected ClassCastException when passing a non‑Double object");
        } catch (ClassCastException expected) {
            // expected exception
        }

        // Negative test – passing null should throw NullPointerException
        try {
            DoubleConversions.toDate(null, mockConverter);
            fail("Expected NullPointerException when passing null as the source object");
        } catch (NullPointerException expected) {
            // expected exception
        }
    }
}
