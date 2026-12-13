package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableList;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Tests for {@link SealableList#hashCode()}.
 */
public class SealableList_hashCode_2_STest {

    @Test
    public void testHashCode() {
        // Create two SealableLists with identical contents
        SealableList<String> list1 = new SealableList<String>();
        list1.add("alpha");
        list1.add("beta");
        SealableList<String> list2 = new SealableList<String>();
        list2.add("alpha");
        list2.add("beta");

        // Their hashCodes must be equal
        assertEquals("Hash codes of equal SealableLists should match", list1.hashCode(), list2.hashCode());

        // Changing the content of one list must change its hashCode
        list2.add("gamma");
        assertNotEquals("Hash code should change when the list content changes", list1.hashCode(), list2.hashCode());

        // The hashCode of a SealableList must be the same as that of a standard List with the same elements
        List<String> javaList = new ArrayList<>();
        javaList.add("alpha");
        javaList.add("beta");
        assertEquals("SealableList hashCode should match java.util.List hashCode with same elements",
                javaList.hashCode(), list1.hashCode());
    }
}
