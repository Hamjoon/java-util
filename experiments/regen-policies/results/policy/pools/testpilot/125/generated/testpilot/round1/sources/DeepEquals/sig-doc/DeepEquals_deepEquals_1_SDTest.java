package com.cedarsoftware.util;

import com.cedarsoftware.util.DeepEquals;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.*;

public class DeepEquals_deepEquals_1_SDTest {

    /** Simple bean with a custom equals implementation. */
    static class MyBean {
        final int value;
        MyBean(int value) { this.value = value; }

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (!(o instanceof MyBean)) return false;
            MyBean other = (MyBean) o;
            // custom logic: beans are equal only when their values are equal
            return this.value == other.value;
        }

        @Override
        public int hashCode() {
            return Objects.hash(value);
        }
    }

    @Test
    public void testDeepEquals() {
        // 1. Simple null handling
        assertTrue(DeepEquals.deepEquals(null, null));
        assertFalse(DeepEquals.deepEquals(null, new Object()));

        // 2. Primitive wrapper equality
        assertTrue(DeepEquals.deepEquals(Integer.valueOf(42), Integer.valueOf(42)));
        assertFalse(DeepEquals.deepEquals(Integer.valueOf(42), Integer.valueOf(43)));

        // 3. Collections (Lists)
        List<Integer> listA = Arrays.asList(1, 2, 3);
        List<Integer> listB = Arrays.asList(1, 2, 3);
        List<Integer> listC = Arrays.asList(1, 2, 4);
        assertTrue(DeepEquals.deepEquals(listA, listB));
        assertFalse(DeepEquals.deepEquals(listA, listC));

        // 4. Maps with nested collections
        Map<String, Object> mapA = new HashMap<>();
        mapA.put("numbers", listA);
        mapA.put("flag", Boolean.TRUE);

        Map<String, Object> mapB = new HashMap<>();
        mapB.put("numbers", listB);
        mapB.put("flag", Boolean.TRUE);

        Map<String, Object> mapC = new HashMap<>();
        mapC.put("numbers", listC);
        mapC.put("flag", Boolean.TRUE);

        assertTrue(DeepEquals.deepEquals(mapA, mapB));
        assertFalse(DeepEquals.deepEquals(mapA, mapC));

        // 5. Arrays
        int[] arrA = {1, 2, 3};
        int[] arrB = {1, 2, 3};
        int[] arrC = {1, 2, 4};
        assertTrue(DeepEquals.deepEquals(arrA, arrB));
        assertFalse(DeepEquals.deepEquals(arrA, arrC));

        // 6. Custom objects with overridden equals
        MyBean bean1 = new MyBean(5);
        MyBean bean2 = new MyBean(5);
        MyBean bean3 = new MyBean(6);
        assertTrue(DeepEquals.deepEquals(bean1, bean2));
        assertFalse(DeepEquals.deepEquals(bean1, bean3));

        // 7. Mixed structure containing custom objects
        List<MyBean> beanListA = Arrays.asList(new MyBean(1), new MyBean(2));
        List<MyBean> beanListB = Arrays.asList(new MyBean(1), new MyBean(2));
        List<MyBean> beanListC = Arrays.asList(new MyBean(1), new MyBean(3));
        assertTrue(DeepEquals.deepEquals(beanListA, beanListB));
        assertFalse(DeepEquals.deepEquals(beanListA, beanListC));
    }
}
