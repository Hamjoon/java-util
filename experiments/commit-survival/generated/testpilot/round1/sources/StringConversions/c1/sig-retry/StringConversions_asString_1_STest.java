package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.ClassUtilities;
import com.cedarsoftware.util.DateUtilities;
import com.cedarsoftware.util.StringUtilities;
import com.cedarsoftware.util.ArrayUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.*;

public class StringConversions_asString_1_STest {

    @Test
    public void testAsString() {
        // null handling
        assertNull(StringConversions.asString(null));

        // simple CharSequence
        assertEquals("hello", StringConversions.asString("hello"));

        // primitive wrapper
        assertEquals("123", StringConversions.asString(Integer.valueOf(123)));

        // primitive array
        int[] intArray = {1, 2, 3};
        assertEquals(Arrays.toString(intArray), StringConversions.asString(intArray));

        // object array
        String[] strArray = {"a", "b", "c"};
        assertEquals(Arrays.toString(strArray), StringConversions.asString(strArray));

        // collection
        List<Integer> list = Arrays.asList(5, 6, 7);
        assertEquals(list.toString(), StringConversions.asString(list));

        // map (LinkedHashMap preserves order for deterministic test)
        Map<String, Integer> map = new LinkedHashMap<>();
        map.put("x", 1);
        map.put("y", 2);
        String mapString = StringConversions.asString(map);
        assertEquals(map.toString(), mapString);
        assertThat(mapString, Matchers.containsString("x=1"));
        assertThat(mapString, Matchers.containsString("y=2"));

        // date
        Date epoch = new Date(0L);
        String dateString = StringConversions.asString(epoch);
        assertNotNull(dateString);
        // The default Date.toString() for the epoch contains the year 1970
        assertTrue(dateString.contains("1970"));
    }
}
