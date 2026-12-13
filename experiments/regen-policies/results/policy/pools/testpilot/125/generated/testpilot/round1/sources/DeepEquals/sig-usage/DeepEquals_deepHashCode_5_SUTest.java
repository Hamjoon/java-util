package com.cedarsoftware.util;

import com.cedarsoftware.util.DeepEquals;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.*;

public class DeepEquals_deepHashCode_5_SUTest {

    @Test
    public void testDeepHashCode() {
        // ----- null handling -----
        assertEquals("null should produce hash 0", 0, DeepEquals.deepHashCode(null));

        // ----- primitive array -----
        int[] intArray1 = {1, 2, 3, 4};
        int[] intArray2 = {1, 2, 3, 4};
        int[] intArray3 = {4, 3, 2, 1};

        assertEquals("identical int arrays must have same deep hash",
                DeepEquals.deepHashCode(intArray1),
                DeepEquals.deepHashCode(intArray2));

        assertNotEquals("different int arrays should have different deep hash",
                DeepEquals.deepHashCode(intArray1),
                DeepEquals.deepHashCode(intArray3));

        // ----- collection with nested structures -----
        List<String> listA = Arrays.asList("alpha", "beta", "gamma");
        List<String> listB = Arrays.asList("alpha", "beta", "gamma");
        List<String> listC = Arrays.asList("gamma", "beta", "alpha");

        Map<String, Object> map1 = new HashMap<>();
        map1.put("numbers", intArray1);
        map1.put("list", listA);
        map1.put("flag", true);

        Map<String, Object> map2 = new HashMap<>();
        map2.put("numbers", intArray2);
        map2.put("list", listB);
        map2.put("flag", true);

        Map<String, Object> map3 = new HashMap<>();
        map3.put("numbers", intArray3); // different order
        map3.put("list", listC);        // different order
        map3.put("flag", false);        // different value

        // equal maps must yield equal deep hash codes
        assertEquals("deep hash codes of equal maps must match",
                DeepEquals.deepHashCode(map1),
                DeepEquals.deepHashCode(map2));

        // different maps should (very likely) yield different hash codes
        assertNotEquals("deep hash codes of different maps should differ",
                DeepEquals.deepHashCode(map1),
                DeepEquals.deepHashCode(map3));

        // ----- custom object with fields -----
        class SimpleBean {
            int id;
            String name;
            List<Integer> scores;

            SimpleBean(int id, String name, List<Integer> scores) {
                this.id = id;
                this.name = name;
                this.scores = scores;
            }
        }

        SimpleBean bean1 = new SimpleBean(42, "Answer", Arrays.asList(7, 8, 9));
        SimpleBean bean2 = new SimpleBean(42, "Answer", Arrays.asList(7, 8, 9));
        SimpleBean bean3 = new SimpleBean(43, "Question", Arrays.asList(9, 8, 7));

        assertEquals("deep hash codes of equal beans must match",
                DeepEquals.deepHashCode(bean1),
                DeepEquals.deepHashCode(bean2));

        assertNotEquals("deep hash codes of different beans should differ",
                DeepEquals.deepHashCode(bean1),
                DeepEquals.deepHashCode(bean3));
    }
}
