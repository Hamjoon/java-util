package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentList;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Collections;

public class ConcurrentList_hashCode_2_STest {

    @Test
    public void testHashCode() {
        // Create two lists with identical contents
        ConcurrentList<String> list1 = new ConcurrentList<>();
        list1.add("alpha");
        list1.add("beta");
        list1.add("gamma");

        ConcurrentList<String> list2 = new ConcurrentList<>();
        list2.add("alpha");
        list2.add("beta");
        list2.add("gamma");

        // The hash codes must be equal for equal contents
        assertEquals("Hash codes should match for equal lists", list1.hashCode(), list2.hashCode());

        // Hash code must be consistent across multiple invocations
        int firstHash = list1.hashCode();
        int secondHash = list1.hashCode();
        assertEquals("Hash code should be stable across calls", firstHash, secondHash);

        // Changing the contents should (very likely) change the hash code
        list2.add("delta");
        assertNotEquals("Hash codes should differ after mutation", list1.hashCode(), list2.hashCode());

        // An empty ConcurrentList should have the same hash code as an empty standard List
        ConcurrentList<Object> empty = new ConcurrentList<>();
        assertEquals("Empty list hash code should match Collections.emptyList()", 
                     Collections.emptyList().hashCode(), empty.hashCode());
    }
}
