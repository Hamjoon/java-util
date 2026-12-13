package com.cedarsoftware.util.convert;

import org.junit.Test;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class MapConversions_toSqlDate_18_SBTest {

    @Test
    public void testToSqlDate() {
        // Arrange: a java.util.Date instance and a map that mimics the expected input format
        Date now = new Date();
        Map<String, Object> map = new HashMap<>();
        // The MapConversions implementation expects a "time" entry containing the epoch millis
        map.put("time", now.getTime());

        // A mock Converter is required by the method signature but is not used for this path
        Converter mockConverter = mock(Converter.class);

        // Act: convert the map to java.sql.Date via MapConversions
        java.sql.Date sqlDate = MapConversions.toSqlDate(map, mockConverter);

        // Assert: the resulting java.sql.Date should represent the same instant as the original Date
        assertNotNull("Resulting java.sql.Date should not be null", sqlDate);
        assertEquals("The epoch milliseconds should match the original Date",
                     now.getTime(), sqlDate.getTime());
    }
}
