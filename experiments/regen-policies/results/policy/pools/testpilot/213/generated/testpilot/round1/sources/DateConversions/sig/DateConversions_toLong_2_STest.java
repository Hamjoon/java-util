package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.DateConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.util.Date;

/**
 * Tests for {@link DateConversions#toLong(Object, Converter)}.
 */
public class DateConversions_toLong_2_STest {

    @Test
    public void testToLong() {
        // 1) Direct conversion from java.util.Date – no Converter needed.
        Date date = new Date(123_456_789L);
        long resultFromDate = DateConversions.toLong(date, null);
        assertEquals("Date should be converted to its epoch milli value", date.getTime(), resultFromDate);

        // 2) Indirect conversion via a supplied Converter (e.g., a String that represents a number).
        //    We mock a Converter that knows how to turn a String into a Long.
        @SuppressWarnings("unchecked")
        Converter mockConverter = Mockito.mock(Converter.class);
        String numericString = "987654321";
        long expectedLong = 987_654_321L;

        // The real Converter API in Cedarsoft is: <T> T convert(Object from, Class<T> toClass)
        // We set up the mock to return the expected long when asked to convert the string to Long.
        Mockito.when(mockConverter.convert(Mockito.eq(numericString), Mockito.eq(Long.class)))
               .thenReturn(expectedLong);

        long resultFromString = DateConversions.toLong(numericString, mockConverter);
        assertEquals("String should be converted to long via the supplied Converter", expectedLong, resultFromString);

        // Verify that the mock was actually invoked with the expected arguments.
        Mockito.verify(mockConverter, Mockito.times(1))
               .convert(Mockito.eq(numericString), Mockito.eq(Long.class));
    }
}
