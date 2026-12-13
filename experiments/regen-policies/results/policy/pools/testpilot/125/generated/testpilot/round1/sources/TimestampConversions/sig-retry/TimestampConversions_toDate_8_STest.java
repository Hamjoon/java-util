package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.TimestampConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.sql.Timestamp;
import java.util.Date;

/**
 * Tests for {@link TimestampConversions#toDate(Object, Converter)}.
 */
public class TimestampConversions_toDate_8_STest {

    @Test
    public void testToDate() {
        // ------------------------------------------------------------
        // 1) When the source object is NOT a java.sql.Timestamp the method
        //    should throw a ClassCastException (the current implementation
        //    casts the source directly to Timestamp without type checking).
        // ------------------------------------------------------------
        Converter mockConverter = Mockito.mock(Converter.class);
        String dateString = "2021-01-01T00:00:00Z";

        // Expect a ClassCastException when a String is supplied.
        ClassCastException thrown = assertThrows(
                ClassCastException.class,
                () -> TimestampConversions.toDate(dateString, mockConverter)
        );
        assertTrue("Exception message should mention java.sql.Timestamp",
                thrown.getMessage().contains("java.sql.Timestamp"));

        // No interaction with the mock converter should have occurred.
        Mockito.verifyNoInteractions(mockConverter);

        // ------------------------------------------------------------
        // 2) When the source object is a java.sql.Timestamp the method should
        //    convert it directly to a java.util.Date without invoking the
        //    Converter.
        // ------------------------------------------------------------
        Timestamp ts = new Timestamp(123_456_789L);
        Date expectedFromTimestamp = new Date(ts.getTime());

        Date actualFromTimestamp = TimestampConversions.toDate(ts, mockConverter);

        assertEquals("Timestamp should be converted to Date with identical epoch millis",
                expectedFromTimestamp, actualFromTimestamp);

        // The converter must still not have been used for the Timestamp case.
        Mockito.verifyNoInteractions(mockConverter);
    }
}
