package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.DoubleConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.util.Date;

/**
 * Tests for {@link DoubleConversions#toDate(Object, Converter)}.
 */
public class DoubleConversions_toDate_2_SBTest {

    @Test
    public void testToDate() {
        // Arrange – a mock Converter (the method does not use it, but the signature requires it)
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act & Assert – typical positive double
        Double d1 = 12345.678;
        Date date1 = DoubleConversions.toDate(d1, mockConverter);
        assertEquals((long) (d1 * 1000), date1.getTime());

        // Act & Assert – zero
        Double d2 = 0.0;
        Date date2 = DoubleConversions.toDate(d2, mockConverter);
        assertEquals(0L, date2.getTime());

        // Act & Assert – negative double
        Double d3 = -10.5;
        Date date3 = DoubleConversions.toDate(d3, mockConverter);
        assertEquals((long) (d3 * 1000), date3.getTime());

        // Verify that the converter is never touched (the method only uses the double value)
        Mockito.verifyZeroInteractions(mockConverter);

        // Act & Assert – passing a non‑Double should result in a ClassCastException
        try {
            DoubleConversions.toDate("not a double", mockConverter);
            fail("Expected ClassCastException when passing a non‑Double object");
        } catch (ClassCastException expected) {
            // expected exception
        }
    }
}
