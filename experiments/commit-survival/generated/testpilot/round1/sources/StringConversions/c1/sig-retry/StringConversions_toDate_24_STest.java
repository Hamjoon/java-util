package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.StringConversions;
import org.junit.Test;

import java.time.ZoneId;
import java.util.Date;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class StringConversions_toDate_24_STest {

    @Test
    public void testToDate() {
        /* -------------------------------------------------------------
         * Arrange – a mock Converter that will be used for non‑Date inputs
         * ------------------------------------------------------------- */
        Converter mockConverter = mock(Converter.class);
        ConverterOptions mockOptions = mock(ConverterOptions.class);

        // the implementation of StringConversions.toDate() queries the
        // ConverterOptions for a ZoneId – provide a non‑null stub to avoid NPE
        when(mockConverter.getOptions()).thenReturn(mockOptions);
        when(mockOptions.getZoneId()).thenReturn(ZoneId.systemDefault());

        Date expectedDate = new Date(123456789L);
        when(mockConverter.convert("2020-01-01", Date.class)).thenReturn(expectedDate);

        /* -------------------------------------------------------------
         * Act – convert a String to a Date using the mock Converter
         * ------------------------------------------------------------- */
        Date actualFromString = StringConversions.toDate("2020-01-01", mockConverter);

        /* -------------------------------------------------------------
         * Assert – the mock should have been consulted and the returned
         * Date must match the stubbed value
         * ------------------------------------------------------------- */
        assertSame("Converter should return the expected Date instance",
                expectedDate, actualFromString);
        verify(mockConverter, times(1)).convert("2020-01-01", Date.class);

        /* -------------------------------------------------------------
         * Reset the mocks so that the verification of “no further
         * interactions” only concerns the second part of the test.
         * ------------------------------------------------------------- */
        reset(mockConverter, mockOptions);
        // (no stubbing needed for the second call – it never touches the converter)

        /* -------------------------------------------------------------
         * Act – pass an already‑Date instance; the method should return it unchanged
         * ------------------------------------------------------------- */
        Date directDate = new Date();
        Date actualFromDate = StringConversions.toDate(directDate, mockConverter);

        /* -------------------------------------------------------------
         * Assert – the same instance is returned and the Converter is not invoked
         * ------------------------------------------------------------- */
        assertSame("When the source is already a Date, it should be returned unchanged",
                directDate, actualFromDate);
        verifyNoMoreInteractions(mockConverter, mockOptions);
    }
}
