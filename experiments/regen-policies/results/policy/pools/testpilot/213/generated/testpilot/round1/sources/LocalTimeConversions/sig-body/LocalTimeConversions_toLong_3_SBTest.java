package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LocalTimeConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.time.LocalTime;
import org.mockito.Mockito;

public class LocalTimeConversions_toLong_3_SBTest {

    @Test
    public void testToLong() {
        // Arrange
        LocalTime time = LocalTime.of(12, 34, 56, 789_000_000); // 12:34:56.789
        Converter mockConverter = Mockito.mock(Converter.class); // not used by the method

        // Act
        long millis = LocalTimeConversions.toLong(time, mockConverter);

        // Assert
        assertEquals(45_296_789L, millis);

        // Additional sanity check for midnight (should be zero)
        long midnightMillis = LocalTimeConversions.toLong(LocalTime.MIDNIGHT, mockConverter);
        assertEquals(0L, midnightMillis);
    }
}
