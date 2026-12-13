package com.cedarsoftware.util;

import com.cedarsoftware.util.Traverser;
import com.cedarsoftware.util.Traverser.ClassInfo;
import com.cedarsoftware.util.Traverser.Visitor;
import org.junit.Test;
import org.junit.Before;
import org.junit.After;
import org.mockito.ArgumentCaptor;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.*;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import static org.mockito.Mockito.*;

public class TraverserTest {

    /** Simple POJO with a primitive and an object field */
    public static class Simple {
        private int id = 42;
        private String name = "simple";

        public Simple() {}
    }

    /** Node class used to build cyclic graphs */
    public static class Node {
        Node next;
        String label;

        Node(String label) { this.label = label; }
    }

    /** Class hierarchy used for ClassInfo skip testing */
    public static class SuperClass { Object field = new Object(); }
    public static class SubClass extends SuperClass { }

    private Traverser traverser;

    @Before
    public void setUp() {
        traverser = new Traverser();
    }

    @After
    public void tearDown() {
        traverser = null;
    }

    @Test
    public void testSimpleObjectTraversal() {
        Simple simple = new Simple();
        Visitor visitor = mock(Visitor.class);

        Traverser.traverse(simple, visitor);

        // Verify that the root Simple object and its non‑primitive field (String) are processed.
        ArgumentCaptor<Object> captor = ArgumentCaptor.forClass(Object.class);
        verify(visitor, atLeastOnce()).process(captor.capture());

        List<Object> visited = captor.getAllValues();
        assertThat(visited, hasItem(simple));
        assertThat(visited, hasItem("simple"));
        // No other objects should be visited.
        assertEquals(2, visited.size());
    }

    @Test
    public void testCycleDetection() {
        Node a = new Node("A");
        Node b = new Node("B");
        a.next = b;
        b.next = a; // creates a cycle

        Visitor visitor = mock(Visitor.class);
        Traverser.traverse(a, visitor);

        ArgumentCaptor<Object> captor = ArgumentCaptor.forClass(Object.class);
        verify(visitor, atLeastOnce()).process(captor.capture());

        List<Object> visited = captor.getAllValues();

        // Both nodes should be visited exactly once.
        assertThat(visited, hasItem(a));
        assertThat(visited, hasItem(b));
        assertEquals(2, visited.size());
    }

    @Test
    public void testArrayTraversal() {
        Object[] array = new Object[] { "one", null, new Integer(2) };
        Visitor visitor = mock(Visitor.class);

        Traverser.traverse(array, visitor);

        ArgumentCaptor<Object> captor = ArgumentCaptor.forClass(Object.class);
        verify(visitor, atLeastOnce()).process(captor.capture());

        List<Object> visited = captor.getAllValues();

        // The array itself, "one" and Integer(2) should be visited.
        assertThat(visited, hasItem(array));
        assertThat(visited, hasItem("one"));
        assertThat(visited, hasItem(2));
        // Null element must be ignored.
        assertEquals(3, visited.size());
    }

    @Test
    public void testSkipClass() {
        Node root = new Node("root");
        root.next = new Node("next");

        Visitor visitor = mock(Visitor.class);
        // Skip the Node class – nothing should be processed.
        Traverser.traverse(root, new Class<?>[] { Node.class }, visitor);

        verify(visitor, never()).process(any());
    }

    @Test
    public void testCollectionTraversal() {
        List<Object> list = new ArrayList<>();
        list.add("x");
        list.add(null);
        list.add(new Integer(5));

        Visitor visitor = mock(Visitor.class);
        Traverser.traverse(list, visitor);

        ArgumentCaptor<Object> captor = ArgumentCaptor.forClass(Object.class);
        verify(visitor, atLeastOnce()).process(captor.capture());

        List<Object> visited = captor.getAllValues();

        // The collection itself, "x" and Integer(5) should be visited.
        assertThat(visited, hasItem(list));
        assertThat(visited, hasItem("x"));
        assertThat(visited, hasItem(5));
        // Null element is ignored.
        assertEquals(3, visited.size());
    }

    @Test
    public void testMapTraversal() {
        Map<Object, Object> map = new HashMap<>();
        map.put("k", "v");
        map.put(null, "ignore"); // key null – should be ignored
        map.put("ignoreKey", null); // value null – should be ignored

        Visitor visitor = mock(Visitor.class);
        Traverser.traverse(map, visitor);

        ArgumentCaptor<Object> captor = ArgumentCaptor.forClass(Object.class);
        verify(visitor, atLeastOnce()).process(captor.capture());

        List<Object> visited = captor.getAllValues();

        // The map itself, key "k" and value "v" should be visited.
        assertThat(visited, hasItem(map));
        assertThat(visited, hasItem("k"));
        assertThat(visited, hasItem("v"));
        // No null keys/values should appear.
        assertEquals(3, visited.size());
    }

    @Test
    public void testClassInfoCachingAndSkipLogic() throws Exception {
        // Obtain the private getClassInfo method via reflection.
        Method getClassInfo = Traverser.class.getDeclaredMethod("getClassInfo", Class.class, Class[].class);
        getClassInfo.setAccessible(true);

        // First call – no skip.
        ClassInfo info1 = (ClassInfo) getClassInfo.invoke(traverser, Simple.class, null);
        // Second call – should return the same cached instance.
        ClassInfo info2 = (ClassInfo) getClassInfo.invoke(traverser, Simple.class, null);
        assertSame("ClassInfo should be cached and reused", info1, info2);

        // Verify that _skip flag is false for a non‑skipped class.
        Field skipField = ClassInfo.class.getDeclaredField("_skip");
        skipField.setAccessible(true);
        boolean skipFlag = (Boolean) skipField.get(info1);
        assertFalse("ClassInfo for Simple should not be marked as skip", skipFlag);

        // Now test skip logic: skip SuperClass, request ClassInfo for SubClass.
        ClassInfo subInfo = (ClassInfo) getClassInfo.invoke(traverser, SubClass.class, new Class<?>[]{ SuperClass.class });
        boolean subSkip = (Boolean) skipField.get(subInfo);
        assertTrue("SubClass should be marked as skip because its superclass is in the skip list", subSkip);
    }

    @Test
    public void testWalkFieldsProcessesOnlyReferenceFields() throws Exception {
        // Create a class with both primitive and reference fields.
        class Mixed {
            int primitive = 10;
            String ref = "refString";
            List<Integer> list = Arrays.asList(1, 2, 3);
        }

        Mixed mixed = new Mixed();

        // Use a spy Visitor to capture the order of processing.
        Visitor visitor = mock(Visitor.class);
        Traverser.traverse(mixed, visitor);

        ArgumentCaptor<Object> captor = ArgumentCaptor.forClass(Object.class);
        verify(visitor, atLeastOnce()).process(captor.capture());

        List<Object> visited = captor.getAllValues();

        // The root Mixed object, its String field, and its List should be visited.
        assertThat(visited, hasItem(mixed));
        assertThat(visited, hasItem("refString"));
        assertThat(visited, hasItem(mixed.list));
        // Primitive field should not generate a separate visit.
        assertThat(visited, not(hasItem(10)));
        // Total visited objects should be exactly 3.
        assertEquals(3, visited.size());
    }
}
