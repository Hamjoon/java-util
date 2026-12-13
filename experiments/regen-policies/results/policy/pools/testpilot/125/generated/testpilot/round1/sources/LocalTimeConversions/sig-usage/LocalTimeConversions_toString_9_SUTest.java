package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LocalTimeConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import java.time.LocalTime;
import static org.junit.Assert.*;

import org.mockito.Mockito;

/**
 * Tests for {@link LocalTimeConversions#toString(Object, Converter)}.
 */
public class LocalTimeConversions_toString_9_SUTest {

    @Test
    public void testToString() {
        // -----------------------------------------------------------------
        // 1) Direct conversion when the source object is already a LocalTime.
        //    The method should return the ISO‑8601 representation and must
        //    NOT invoke the supplied Converter (null is acceptable here).
        // -----------------------------------------------------------------
        LocalTime direct = LocalTime.of(9, 15, 30);
        String directResult = LocalTimeConversions.toString(direct, null);
        assertEquals("09:15:30", directResult);

        // -----------------------------------------------------------------
        // 2) Indirect conversion when the source object is a String.
        //    The method should delegate to the provided Converter to obtain a
        //    LocalTime instance and then return its string representation.
        // -----------------------------------------------------------------
        Converter mockConverter = Mockito.mock(Converter.class);
        LocalTime converted = LocalTime.of(12, 34, 56);
        Mockito.when(mockConverter.convert("12:34:56", LocalTime.class)).thenReturn(converted);

        String indirectResult = LocalTimeConversions.toString("12:34:56", mockConverter);
        assertEquals("12:34:56", indirectResult);

        // Verify that the mock was used exactly as expected.
        Mockito.verify(mockConverter).convert("12:34:56", LocalTime.class);
        Mockito.verifyNoMoreInteractions(mockConverter);
    }
}
