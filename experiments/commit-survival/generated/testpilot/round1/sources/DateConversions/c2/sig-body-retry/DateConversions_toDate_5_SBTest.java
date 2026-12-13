package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.DateConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.util.Date;

public class DateConversions_toDate_5_SBTest {

    @Test
    public void testToDate() {
        // ---------- Scenario 1: input is a Long ----------
        Long millis = 1609459200000L; // 2021‑01‑01T00:00:00Z
        Converter mockConverterForLong = Mockito.mock(Converter.class);
        // The converter should return a Date when asked to convert a Long to Date
        Mockito.when(mockConverterForLong.convert(millis, Date.class)).thenReturn(new Date(millis));

        Date resultFromLong = DateConversions.toDate(millis, mockConverterForLong);
        assertEquals("Date created from Long should match expected value", new Date(millis), resultFromLong);
        // Verify that the converter was actually invoked with the expected arguments
        Mockito.verify(mockConverterForLong).convert(millis, Date.class);

        // ---------- Scenario 2: input is a String that needs conversion ----------
        String millisString = "1609459200000";
        Converter mockConverterForString = Mockito.mock(Converter.class);
        // Simulate conversion of the String directly to a Date
        Mockito.when(mockConverterForString.convert(millisString, Date.class)).thenReturn(new Date(millis));

        Date resultFromString = DateConversions.toDate(millisString, mockConverterForString);
        assertEquals("Date created from String should match expected value", new Date(millis), resultFromString);
        // Verify that the converter was called with the correct arguments
        Mockito.verify(mockConverterForString).convert(millisString, Date.class);
    }
}
