package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.NumberConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.sql.Timestamp;
import java.util.Date;

/**
 * Tests for {@link NumberConversions#toTimestamp(Object, Converter)}.
 */
public class NumberConversions_toTimestamp_31_STest {

    @Test
    public void testToTimestamp() {
        // Arrange – a mock Converter (the implementation of NumberConversions does not use it for
        // primitive/Date inputs, but the method signature requires it)
        Converter mockConverter = Mockito.mock(Converter.class);

        // 1. Long value (milliseconds since epoch)
        Long longMillis = 1622548800000L; // 2021‑06‑01 00:00:00 UTC
        Timestamp tsFromLong = NumberConversions.toTimestamp(longMillis, mockConverter);
        assertNotNull("Timestamp from Long should not be null", tsFromLong);
        assertEquals("Timestamp from Long should preserve the exact millisecond value",
                longMillis.longValue(), tsFromLong.getTime());

        // 2. Integer value (treated as milliseconds)
        Integer intMillis = 123456789; // 1970‑01‑02 10:17:36.789 UTC
        Timestamp tsFromInt = NumberConversions.toTimestamp(intMillis, mockConverter);
        assertNotNull("Timestamp from Integer should not be null", tsFromInt);
        assertEquals("Timestamp from Integer should preserve the exact millisecond value",
                intMillis.longValue(), tsFromInt.getTime());

        // 3. Double value (fractional part is ignored by the conversion)
        Double doubleMillis = 1622548800000.0;
        Timestamp tsFromDouble = NumberConversions.toTimestamp(doubleMillis, mockConverter);
        assertNotNull("Timestamp from Double should not be null", tsFromDouble);
        assertEquals("Timestamp from Double should preserve the exact millisecond value",
                doubleMillis.longValue(), tsFromDouble.getTime());

        // 4. java.util.Date instance
        Date date = new Date(longMillis);
        Timestamp tsFromDate = NumberConversions.toTimestamp(date, mockConverter);
        assertNotNull("Timestamp from Date should not be null", tsFromDate);
        assertEquals("Timestamp from Date should preserve the exact millisecond value",
                longMillis.longValue(), tsFromDate.getTime());
    }
}
