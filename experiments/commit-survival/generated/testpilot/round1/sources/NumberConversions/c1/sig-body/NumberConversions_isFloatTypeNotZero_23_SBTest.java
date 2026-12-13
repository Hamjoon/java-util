package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.NumberConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link NumberConversions#isFloatTypeNotZero(Object, Converter)}.
 */
public class NumberConversions_isFloatTypeNotZero_23_SBTest {

    @Test
    public void testIsFloatTypeNotZero() {
        // ------------------------------------------------------------
        // 1. Verify that a non‑zero value returned by the Converter
        //    causes the method to return true.
        // ------------------------------------------------------------
        Converter mockConverter = Mockito.mock(Converter.class);
        // The NumberConversions.toDouble implementation asks the converter
        // to convert the source object to a Double.  We simulate that
        // conversion here.
        Mockito.when(mockConverter.convert(Mockito.eq("nonZero"), Mockito.eq(Double.class)))
               .thenReturn(3.14);

        assertTrue("Non‑zero value should be reported as true",
                NumberConversions.isFloatTypeNotZero("nonZero", mockConverter));

        // ------------------------------------------------------------
        // 2. Verify that a zero value returned by the Converter
        //    causes the method to return false.
        // ------------------------------------------------------------
        Mockito.when(mockConverter.convert(Mockito.eq("zero"), Mockito.eq(Double.class)))
               .thenReturn(0.0);

        assertFalse("Zero value should be reported as false",
                NumberConversions.isFloatTypeNotZero("zero", mockConverter));

        // ------------------------------------------------------------
        // 3. Verify that a null source object (or a null converter) is
        //    treated as zero and therefore returns false.
        // ------------------------------------------------------------
        assertFalse("Null source should be reported as false",
                NumberConversions.isFloatTypeNotZero(null, mockConverter));

        assertFalse("Null converter should be reported as false",
                NumberConversions.isFloatTypeNotZero("any", null));
    }
}
