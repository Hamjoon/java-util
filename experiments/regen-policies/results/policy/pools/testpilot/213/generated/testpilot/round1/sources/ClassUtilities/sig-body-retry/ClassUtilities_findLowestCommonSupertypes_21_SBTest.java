package com.cedarsoftware.util;

import com.cedarsoftware.util.ClassUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Set;
import java.util.HashSet;
import java.util.Collections;
import java.util.Arrays;
import java.io.Serializable;
import java.io.Externalizable;
import java.lang.Cloneable;
import java.util.List;
import java.util.ArrayList;
import java.util.LinkedList;
import java.util.AbstractList;
import java.lang.Comparable;
import java.lang.constant.Constable;
import java.lang.constant.ConstantDesc;

public class ClassUtilities_findLowestCommonSupertypes_21_SBTest {

    @Test
    public void testFindLowestCommonSupertypes() {
        // 1. Same class – should return the class itself
        Set<Class<?>> sameClass = ClassUtilities.findLowestCommonSupertypes(Integer.class, Integer.class);
        assertEquals(Collections.singleton(Integer.class), sameClass);

        // 2. Unrelated concrete classes (String vs Integer) – lowest common supertypes are
        //    Comparable, Constable and ConstantDesc
        Set<Class<?>> stringInteger = ClassUtilities.findLowestCommonSupertypes(String.class, Integer.class);
        Set<Class<?>> expectedStringInteger = new HashSet<>(Arrays.asList(
                Comparable.class,
                Constable.class,
                ConstantDesc.class));
        assertEquals(expectedStringInteger, stringInteger);

        // 3. Two list implementations – lowest common supertype is AbstractList (more specific than List)
        Set<Class<?>> arrayListLinkedList = ClassUtilities.findLowestCommonSupertypes(ArrayList.class, LinkedList.class);
        Set<Class<?>> expectedList = Collections.singleton(AbstractList.class);
        assertEquals(expectedList, arrayListLinkedList);

        // 4. Interface vs implementation – List vs ArrayList should yield List
        Set<Class<?>> listArrayList = ClassUtilities.findLowestCommonSupertypes(List.class, ArrayList.class);
        Set<Class<?>> expectedListInterface = Collections.singleton(List.class);
        assertEquals(expectedListInterface, listArrayList);

        // 5. Verify that excluded types (Object, Serializable, Externalizable, Cloneable) are not present
        Set<Class<?>> excludedCheck = ClassUtilities.findLowestCommonSupertypes(String.class, StringBuilder.class);
        assertFalse("Result should not contain Object", excludedCheck.contains(Object.class));
        assertFalse("Result should not contain Serializable", excludedCheck.contains(Serializable.class));
        assertFalse("Result should not contain Externalizable", excludedCheck.contains(Externalizable.class));
        assertFalse("Result should not contain Cloneable", excludedCheck.contains(Cloneable.class));
    }
}
