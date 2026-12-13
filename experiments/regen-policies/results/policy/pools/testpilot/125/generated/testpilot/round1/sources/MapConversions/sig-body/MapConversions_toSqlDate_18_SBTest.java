package com.cedarsoftware.util.convert;

import org.junit.Test;
import java.util.Date;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class MapConversions_toSqlDate_18_SBTest {

    @Test
    public void testToSqlDate() {
        // Arrange: a java.util.Date instance and a mock Converter (not used for this path)
        Date now = new Date();
        Converter mockConverter = mock(Converter.class);

        // Act: convert the java.util.Date to java.sql.Date via MapConversions
        java.sql.Date sqlDate = MapConversions.toSqlDate(now, mockConverter);

        // Assert: the resulting java.sql.Date should represent the same instant as the original Date
        assertNotNull("Resulting java.sql.Date should not be null", sqlDate);
        assertEquals("The epoch milliseconds should match the original Date",
                     now.getTime(), sqlDate.getTime());
    }
}
