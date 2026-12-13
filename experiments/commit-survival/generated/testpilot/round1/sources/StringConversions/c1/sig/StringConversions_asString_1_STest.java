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
        String intArrayString = StringConversions.asString(intArray);
        // ArrayUtilities.toString produces a format like "[1, 2, 3]"
        assertEquals(ArrayUtilities.toString(intArray), intArrayString);

        // object array
        String[] strArray = {"a", "b", "c"};
        assertEquals(ArrayUtilities.toString(strArray), StringConversions.asString(strArray));

        // collection
        List<Integer> list = Arrays.asList(5, 6, 7);
        String listString = StringConversions.asString(list);
        // StringUtilities.toString produces a format like "[5, 6, 7]"
        assertEquals(StringUtilities.toString(list), listString);

        // map (LinkedHashMap preserves order for deterministic test)
        Map<String, Integer> map = new LinkedHashMap<>();
        map.put("x", 1);
        map.put("y", 2);
        String mapString = StringConversions.asString(map);
        // StringUtilities.toString produces a format like "{x=1, y=2}"
        assertEquals(StringUtilities.toString(map), mapString);
        assertThat(mapString, Matchers.containsString("x=1"));
        assertThat(mapString, Matchers.containsString("y=2"));

        // date
        Date epoch = new Date(0L);
        String dateString = StringConversions.asString(epoch);
        // DateUtilities.formatDate produces a standard formatted date string
        assertEquals(DateUtilities.formatDate(epoch), dateString);
    }
}
