package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.MapConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link MapConversions#toSqlDate(Object, Converter)}.
 */
public class MapConversions_toSqlDate_18_SBTest {

    @Test
    public void testToSqlDate() {
        // Arrange: a java.util.Date instance (epoch millis based) and a mock Converter.
        java.util.Date now = new java.util.Date();
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act: convert the java.util.Date to java.sql.Date via MapConversions.
        java.sql.Date sqlDate = MapConversions.toSqlDate(now, mockConverter);

        // Assert: the conversion should succeed and preserve the epoch millisecond value.
        assertNotNull("Resulting java.sql.Date must not be null", sqlDate);
        assertEquals("The epoch millisecond value must be identical",
                     now.getTime(), sqlDate.getTime());
    }
}
