package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.DateConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.util.Date;
import java.sql.Timestamp;

public class DateConversions_toLong_2_SBTest {

    @Test
    public void testToLong() {
        // Arrange
        Date date = new Date(123_456_789L);
        Timestamp timestamp = new Timestamp(987_654_321L);
        Converter mockConverter = Mockito.mock(Converter.class); // not used by the method

        // Act & Assert – normal Date
        long dateResult = DateConversions.toLong(date, mockConverter);
        assertEquals("Date conversion should return the same epoch millis", date.getTime(), dateResult);

        // Act & Assert – Timestamp (subclass of Date)
        long tsResult = DateConversions.toLong(timestamp, mockConverter);
        assertEquals("Timestamp conversion should return the same epoch millis", timestamp.getTime(), tsResult);

        // Act & Assert – invalid type should throw ClassCastException
        try {
            DateConversions.toLong("not a date", mockConverter);
            fail("Expected ClassCastException when converting a non‑Date object");
        } catch (ClassCastException expected) {
            // expected exception
        }
    }
}
