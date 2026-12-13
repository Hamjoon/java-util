package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableList;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.ArrayList;

public class SealableList_equals_1_STest {

    @Test
    public void testEquals() {
        // Create two SealableList instances with identical contents
        SealableList<String> listA = new SealableList<>();
        listA.add("alpha");
        listA.add("beta");

        SealableList<String> listB = new SealableList<>();
        listB.add("alpha");
        listB.add("beta");

        // Equality should hold for two lists with the same elements
        assertTrue("Lists with identical elements should be equal", listA.equals(listB));
        assertTrue("Symmetric equality should hold", listB.equals(listA));

        // Equality should also hold when compared to a standard List with the same elements
        ArrayList<String> arrayList = new ArrayList<>();
        arrayList.add("alpha");
        arrayList.add("beta");
        assertTrue("SealableList should be equal to a regular List with same elements", listA.equals(arrayList));

        // Changing the content of one list must break equality
        listA.add("gamma");
        assertFalse("Lists with different elements must not be equal", listA.equals(listB));
        assertFalse("SealableList should not equal a List with different size", listA.equals(arrayList));

        // Equality must be false when compared with null
        assertFalse("List must not be equal to null", listA.equals(null));

        // Equality must be false when compared with an object of a different type
        assertFalse("List must not be equal to an object of a different type", listA.equals("not a list"));
    }
}
