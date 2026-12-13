package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LocalDateConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import java.time.LocalDate;

/**
 * Tests for {@link LocalDateConversions#toLong(Object, Converter)}.
 */
public class LocalDateConversions_toLong_2_STest {

    @Test
    public void testToLong() {
        // Arrange: a known LocalDate whose epoch day we can calculate.
        LocalDate date = LocalDate.of(2020, 5, 15);
        long expectedEpochDay = date.toEpochDay();   // the value LocalDateConversions should return

        // Act: invoke the method under test.
        long actual = LocalDateConversions.toLong(date, null);

        // Assert: the returned long matches the LocalDate's epoch day.
        assertEquals("The conversion of LocalDate to long should equal its epoch day", 
                     expectedEpochDay, actual);
    }
}
