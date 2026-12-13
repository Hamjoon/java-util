package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.TimeZoneConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.util.TimeZone;

public class TimeZoneConversions_toString_1_STest {

    @Test
    public void testToString() {
        // 1) When the source object is a java.util.TimeZone, the method should return its ID.
        TimeZone nyZone = TimeZone.getTimeZone("America/New_York");
        String nyString = TimeZoneConversions.toString(nyZone, null);
        assertEquals("America/New_York", nyString);

        // 2) When the source object is NOT a TimeZone, the method should delegate to the provided Converter.
        Converter mockConverter = Mockito.mock(Converter.class);
        Mockito.when(mockConverter.convert(Mockito.eq(42), Mockito.eq(String.class)))
               .thenReturn("the answer");

        String delegated = TimeZoneConversions.toString(42, mockConverter);
        assertEquals("the answer", delegated);
        Mockito.verify(mockConverter).convert(42, String.class);
    }
}
