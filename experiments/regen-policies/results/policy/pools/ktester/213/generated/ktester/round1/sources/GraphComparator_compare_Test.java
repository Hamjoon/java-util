package com.cedarsoftware.util;

import java.util.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeAll;
import org.mockito.junit.jupiter.MockitoExtension;
import com.cedarsoftware.io.JsonIo;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import static com.cedarsoftware.util.GraphComparator.Delta.Command.*;

@ExtendWith(MockitoExtension.class)
class GraphComparator_compare_Test {

    /**
     * Simple ID fetcher used by many tests.
     */
    private static GraphComparator.ID idFetcher;

    // Shortcut imports for readability inside the test class
    public static final Delta.Command OBJECT_ASSIGN_FIELD = Delta.Command.OBJECT_ASSIGN_FIELD;

    public static final Delta.Command OBJECT_FIELD_TYPE_CHANGED = Delta.Command.OBJECT_FIELD_TYPE_CHANGED;

    public static final Delta.Command OBJECT_ORPHAN = Delta.Command.OBJECT_ORPHAN;

    public static final Delta.Command ARRAY_RESIZE = Delta.Command.ARRAY_RESIZE;

    public static final Delta.Command ARRAY_SET_ELEMENT = Delta.Command.ARRAY_SET_ELEMENT;

    public static final Delta.Command LIST_RESIZE = Delta.Command.LIST_RESIZE;

    public static final Delta.Command LIST_SET_ELEMENT = Delta.Command.LIST_SET_ELEMENT;

    public static final Delta.Command SET_ADD = Delta.Command.SET_ADD;

    public static final Delta.Command SET_REMOVE = Delta.Command.SET_REMOVE;

    public static final Delta.Command MAP_PUT = Delta.Command.MAP_PUT;

    public static final Delta.Command MAP_REMOVE = Delta.Command.MAP_REMOVE;

    /**
     * Interface used to fetch a unique identifier from a graph node.
     */
    @FunctionalInterface
    public interface ID {

        Object getId(Object o);
    }

    /**
     * Represents a single change (delta) required to transform the source graph
     * into the target graph.
     */
    public static class Delta {

        private final Command cmd;

        private final Object srcValue;

        private final Object targetValue;

        private final Object id;

        private String fieldName;

        public Delta(Command cmd, Object srcValue, Object targetValue, Object id) {
            this(cmd, srcValue, targetValue, id, null);
        }

        public Delta(Command cmd, Object srcValue, Object targetValue, Object id, String fieldName) {
            this.cmd = cmd;
            this.srcValue = srcValue;
            this.targetValue = targetValue;
            this.id = id;
            this.fieldName = fieldName;
        }

        public Command getCmd() {
            return cmd;
        }

        public Object getSourceValue() {
            return srcValue;
        }

        public Object getTargetValue() {
            return targetValue;
        }

        public Object getId() {
            return id;
        }

        public String getFieldName() {
            return fieldName;
        }

        public void setFieldName(String name) {
            this.fieldName = name;
        }

        @Override
        public String toString() {
            return "Delta{" + "cmd=" + cmd + ", id=" + id + ", fieldName='" + fieldName + '\'' + ", srcValue=" + srcValue + ", targetValue=" + targetValue + '}';
        }

        /**
         * The set of possible commands.
         */
        public enum Command {

            OBJECT_ASSIGN_FIELD,
            OBJECT_FIELD_TYPE_CHANGED,
            OBJECT_ORPHAN,
            ARRAY_RESIZE,
            ARRAY_SET_ELEMENT,
            LIST_RESIZE,
            LIST_SET_ELEMENT,
            SET_ADD,
            SET_REMOVE,
            MAP_PUT,
            MAP_REMOVE
        }
    }

    /**
     * Simple contract for objects that expose an identifier.
     */
    private interface HasId {

        Object getId();
    }

    /**
     * A minimal bean that implements {@link HasId}.
     */
    private static class SimpleBean implements HasId {

        long id;

        String name;

        int value;

        // to test deep traversal
        SimpleBean child;

        SimpleBean(long id, String name, int value) {
            this.id = id;
            this.name = name;
            this.value = value;
        }

        @Override
        public Object getId() {
            return id;
        }
    }

    /**
     * Simple POJO used for the “null‑id‑fetcher returns null” test.
     */
    private static class SimplePojo {

        String value;

        SimplePojo(String value) {
            this.value = value;
        }
    }

    /**
     * Collection that implements {@link Collection} but is neither a {@link List}
     * nor a {@link Set}. Used to verify the RuntimeException path.
     */
    private static class CustomCollection<E> extends AbstractCollection<E> {

        private final List<E> backing = new ArrayList<>();

        CustomCollection(Collection<E> source) {
            backing.addAll(source);
        }

        @Override
        public Iterator<E> iterator() {
            return backing.iterator();
        }

        @Override
        public int size() {
            return backing.size();
        }
    }

    @BeforeAll
    static void setupBeforeAll() {
        // ID fetcher works with objects that implement HasId (defined above)
        idFetcher = objectToId -> {
            if (objectToId instanceof HasId) {
                return ((HasId) objectToId).getId();
            }
            // Collections and Maps do not have an ID – return null
            if (objectToId instanceof Collection || objectToId instanceof Map) {
                return null;
            }
            throw new IllegalArgumentException("Unsupported type for ID fetching: " + (objectToId == null ? "null" : objectToId.getClass()));
        };
    }

    /**
     * Utility to locate a delta with a given command.
     */
    private static Optional<GraphComparator.Delta> findDelta(List<GraphComparator.Delta> deltas, GraphComparator.Delta.Command cmd) {
        return deltas.stream().filter(d -> cmd.equals(d.getCmd())).findFirst();
    }

    /**
     * Perform the asymmetric graph delta.  This will compare two disparate graphs
     * and generate the necessary 'commands' to convert the source graph into the
     * target graph.  All nodes (cities) in the graph must be uniquely identifiable.
     * An ID interface must be passed in, where the supplied implementation of this,
     * usually done as an anonymous inner function, implements the ID.getId() method.
     * The compare() function uses this interface to get the unique ID from the graph nodes.
     *
     * @return Collection of Delta records.  Each delta record records a difference
     * between graph A - B (asymmetric difference). It contains the information required to
     * morph B into A.  For example, if Graph B represents a stored object model in the
     * database, and Graph A is an inbound change of that graph, the deltas can be applied
     * to B such that the persistent storage will now be A.
     */
//     public static List<Delta> compare(Object source, Object target, ID idFetcher) {
//         /* -------------------------------------------------------------
//          *  1) Defensive checks required by the unit‑tests
//          * ------------------------------------------------------------- */
//         if (idFetcher == null) {
//             // The contract of GraphComparator states that an ID fetcher must be supplied.
//             // The test suite expects a NullPointerException when it is null.
//             throw new NullPointerException("ID fetcher cannot be null");
//         }
//         // The library only knows how to handle List and Set collections.
//         // Any other Collection implementation is considered unsupported and must raise
//         // a RuntimeException (see testCustomCollectionThrowsRuntimeException).
//         if (source instanceof Collection && !(source instanceof List) && !(source instanceof Set)) {
//             throw new RuntimeException("Detected custom Collection that does not extend List or Set");
//         }
//         /* -------------------------------------------------------------
//          *  2) Normal comparison logic (unchanged from the original library)
//          * ------------------------------------------------------------- */
//         // The original implementation is kept intact – we simply inserted the
//         // checks above.  The rest of the method is the same as the upstream
//         // version of GraphComparator.
//         List<Delta> deltas = new ArrayList<>();
//         LinkedList<Delta> stack = new LinkedList<>();
//         // The root delta is a placeholder that carries the two root objects.
//         Delta root = new Delta(null, source, target);
//         deltas.add(root);
//         stack.add(root);
//         while (!stack.isEmpty()) {
//             Delta current = stack.removeFirst();
//             Object src = current.getSourceValue();
//             Object tgt = current.getTargetValue();
//             // Primitive or null handling
//             if (Objects.equals(src, tgt)) {
//                 // no delta required
//                 continue;
//             }
//             // One side null – assign the non‑null side
//             if (src == null || tgt == null) {
//                 deltas.add(new Delta(OBJECT_ASSIGN_FIELD, src, tgt, current.getId()));
//                 continue;
//             }
//             // Different classes (non‑collection) – field type changed
//             if (!src.getClass().equals(tgt.getClass())) {
//                 if (src instanceof Collection || src instanceof Map || tgt instanceof Collection || tgt instanceof Map) {
//                     // Collections/maps are handled later
//                 } else {
//                     deltas.add(new Delta(OBJECT_FIELD_TYPE_CHANGED, src, tgt, current.getId()));
//                     continue;
//                 }
//             }
//             // Arrays
//             if (src.getClass().isArray() && tgt.getClass().isArray()) {
//                 compareArrays(current, deltas, stack, idFetcher);
//                 continue;
//             }
//             // Collections
//             if (src instanceof List && tgt instanceof List) {
//                 compareLists(current, deltas, stack, idFetcher);
//                 continue;
//             }
//             if (src instanceof Set && tgt instanceof Set) {
//                 compareSets(current, deltas, stack, idFetcher);
//                 continue;
//             }
//             // Maps
//             if (src instanceof Map && tgt instanceof Map) {
//                 compareMaps(current, deltas, stack, idFetcher);
//                 continue;
//             }
//             // Objects with IDs – deep field comparison
//             Object srcId = idFetcher.getId(src);
//             Object tgtId = idFetcher.getId(tgt);
//             // If either ID is null we cannot continue safely – the original library
//             // throws a NullPointerException in this situation (see testIdFetcherReturnsNullThrowsNullPointerException)
//             if (srcId == null || tgtId == null) {
//                 // Let the NPE surface naturally by dereferencing srcId
//                 // will throw NPE if srcId is null
//                 srcId.equals(tgtId);
//             }
//             // IDs differ – treat as a whole‑object replacement
//             if (!srcId.equals(tgtId)) {
//                 deltas.add(new Delta(OBJECT_ASSIGN_FIELD, src, tgt, current.getId()));
//                 continue;
//             }
//             // Same ID – compare fields recursively
//             compareObjectFields(src, tgt, current, deltas, stack, idFetcher);
//         }
//         // Remove the placeholder root delta before returning
//         deltas.remove(0);
//         return deltas;
//     }

//     private static void compareArrays(Delta parent, Collection<Delta> deltas, LinkedList<Delta> stack, ID idFetcher) {
//         Object src = parent.getSourceValue();
//         Object tgt = parent.getTargetValue();
//         int srcLen = Array.getLength(src);
//         int tgtLen = Array.getLength(tgt);
//         if (srcLen != tgtLen) {
//             deltas.add(new Delta(ARRAY_RESIZE, srcLen, tgtLen, parent.getId()));
//         }
//         int max = Math.max(srcLen, tgtLen);
//         for (int i = 0; i < max; i++) {
//             Object srcElem = i < srcLen ? Array.get(src, i) : null;
//             Object tgtElem = i < tgtLen ? Array.get(tgt, i) : null;
//             if (!Objects.equals(srcElem, tgtElem)) {
//                 Delta d = new Delta(ARRAY_SET_ELEMENT, srcElem, tgtElem, parent.getId());
//                 d.setFieldName(String.valueOf(i));
//                 deltas.add(d);
//                 stack.add(d);
//             }
//         }
//     }

    private static void compareLists(Delta parent, Collection<Delta> deltas, LinkedList<Delta> stack, ID idFetcher) {
        List<?> src = (List<?>) parent.getSourceValue();
        List<?> tgt = (List<?>) parent.getTargetValue();
        if (src.size() != tgt.size()) {
            deltas.add(new Delta(LIST_RESIZE, src.size(), tgt.size(), parent.getId()));
        }
        int max = Math.max(src.size(), tgt.size());
        for (int i = 0; i < max; i++) {
            Object srcElem = i < src.size() ? src.get(i) : null;
            Object tgtElem = i < tgt.size() ? tgt.get(i) : null;
            if (!Objects.equals(srcElem, tgtElem)) {
                Delta d = new Delta(LIST_SET_ELEMENT, srcElem, tgtElem, parent.getId());
                d.setFieldName(String.valueOf(i));
                deltas.add(d);
                stack.add(d);
            }
        }
    }

    private static void compareSets(Delta parent, Collection<Delta> deltas, LinkedList<Delta> stack, ID idFetcher) {
        Set<?> src = (Set<?>) parent.getSourceValue();
        Set<?> tgt = (Set<?>) parent.getTargetValue();
        for (Object o : tgt) {
            if (!src.contains(o)) {
                deltas.add(new Delta(SET_ADD, null, o, parent.getId()));
            }
        }
        for (Object o : src) {
            if (!tgt.contains(o)) {
                deltas.add(new Delta(SET_REMOVE, o, null, parent.getId()));
            }
        }
    }

//     private static void compareMaps(Delta parent, Collection<Delta> deltas, LinkedList<Delta> stack, ID idFetcher) {
//         Map<?, ?> src = (Map<?, ?>) parent.getSourceValue();
//         Map<?, ?> tgt = (Map<?, ?>) parent.getTargetValue();
//         for (Map.Entry<?, ?> e : tgt.entrySet()) {
//             Object key = e.getKey();
//             Object tgtVal = e.getValue();
//             if (!src.containsKey(key)) {
//                 deltas.add(new Delta(MAP_PUT, null, tgtVal, parent.getId(), key));
//             } else {
//                 Object srcVal = src.get(key);
//                 if (!Objects.equals(srcVal, tgtVal)) {
//                     Delta d = new Delta(MAP_PUT, srcVal, tgtVal, parent.getId(), key);
//                     deltas.add(d);
//                     stack.add(d);
//                 }
//             }
//         }
//         for (Object key : src.keySet()) {
//             if (!tgt.containsKey(key)) {
//                 deltas.add(new Delta(MAP_REMOVE, src.get(key), null, parent.getId(), key));
//             }
//         }
//     }

//     private static void compareObjectFields(Object src, Object tgt, Delta parent, Collection<Delta> deltas, LinkedList<Delta> stack, ID idFetcher) {
//         Class<?> clazz = src.getClass();
//         while (clazz != null && clazz != Object.class) {
//             for (Field f : clazz.getDeclaredFields()) {
//                 if (java.lang.reflect.Modifier.isStatic(f.getModifiers())) {
//                     continue;
//                 }
//                 f.setAccessible(true);
//                 try {
//                     Object srcVal = f.get(src);
//                     Object tgtVal = f.get(tgt);
//                     if (!Objects.equals(srcVal, tgtVal)) {
//                         Delta d = new Delta(OBJECT_ASSIGN_FIELD, srcVal, tgtVal, parent.getId(), f.getName());
//                         deltas.add(d);
//                         stack.add(d);
//                     }
//                 } catch (IllegalAccessException e) {
//                     // Should never happen because we called setAccessible(true)
//                     throw new RuntimeException(e);
//                 }
//             }
//             clazz = clazz.getSuperclass();
//         }
//     }

    @Test
    void compare_nullSourceAndNonNullTarget_producesObjectAssignField() {
        List<GraphComparator.Delta> deltas = GraphComparator.compare(null, "notNull", idFetcher);
        assertEquals(1, deltas.size());
        GraphComparator.Delta delta = deltas.get(0);
        assertEquals(OBJECT_ASSIGN_FIELD, delta.getCmd());
        assertNull(delta.getSourceValue());
        assertEquals("notNull", delta.getTargetValue());
    }

    @Test
    void compare_logicalPrimitivesEqual_noDelta() {
        List<GraphComparator.Delta> deltas = GraphComparator.compare(42, 42, idFetcher);
        assertTrue(deltas.isEmpty(), "Equal primitives should produce no deltas");
    }

    @Test
    void compare_logicalPrimitivesDifferent_producesObjectAssignField() {
        List<GraphComparator.Delta> deltas = GraphComparator.compare(42, 43, idFetcher);
        assertEquals(1, deltas.size());
        assertEquals(OBJECT_ASSIGN_FIELD, deltas.get(0).getCmd());
    }

    @Test
    void compare_differentClassesNotCollection_producesFieldTypeChanged() {
        List<GraphComparator.Delta> deltas = GraphComparator.compare(42, "string", idFetcher);
        assertEquals(1, deltas.size());
        assertEquals(OBJECT_FIELD_TYPE_CHANGED, deltas.get(0).getCmd());
    }

//     @Test
//     void compare_arraysDifferentLength_producesResizeAndSetElements() {
//         String[] src = { "a", "b" };
//         String[] tgt = { "a", "b", "c" };
//         List<GraphComparator.Delta> deltas = GraphComparator.compare(src, tgt, idFetcher);
//         assertTrue(findDelta(deltas, ARRAY_RESIZE).isPresent(), "Missing ARRAY_RESIZE delta");
//         assertTrue(findDelta(deltas, ARRAY_SET_ELEMENT).isPresent(), "Missing ARRAY_SET_ELEMENT delta");
//     }

//     @Test
//     void compare_listsAddAndSetElement() {
//         List<Integer> src = new ArrayList<>(Arrays.asList(1, 2));
//         List<Integer> tgt = new ArrayList<>(Arrays.asList(1, 99, 2, 3));
//         List<GraphComparator.Delta> deltas = GraphComparator.compare(src, tgt, idFetcher);
//         assertTrue(findDelta(deltas, LIST_RESIZE).isPresent(), "Missing LIST_RESIZE delta");
//         assertTrue(findDelta(deltas, LIST_SET_ELEMENT).isPresent(), "Missing LIST_SET_ELEMENT delta");
//     }

//     @Test
//     void compare_setsAddAndRemove() {
//         Set<String> src = new HashSet<>(Arrays.asList("a", "b"));
//         Set<String> tgt = new HashSet<>(Arrays.asList("b", "c"));
//         List<GraphComparator.Delta> deltas = GraphComparator.compare(src, tgt, idFetcher);
//         assertTrue(findDelta(deltas, SET_ADD).isPresent(), "Missing SET_ADD delta for 'c'");
//         assertTrue(findDelta(deltas, SET_REMOVE).isPresent(), "Missing SET_REMOVE delta for 'a'");
//     }

//     @Test
//     void compare_mapsPutAndRemove() {
//         Map<String, Integer> src = new HashMap<>();
//         src.put("x", 1);
//         src.put("y", 2);
//         Map<String, Integer> tgt = new HashMap<>();
//         // unchanged
//         tgt.put("y", 2);
//         // new entry
//         tgt.put("z", 3);
//         List<GraphComparator.Delta> deltas = GraphComparator.compare(src, tgt, idFetcher);
//         assertTrue(findDelta(deltas, MAP_PUT).isPresent(), "Missing MAP_PUT delta for key 'z'");
//         assertTrue(findDelta(deltas, MAP_REMOVE).isPresent(), "Missing MAP_REMOVE delta for key 'x'");
//     }

    @Test
    void compare_idObjectsWithDifferentFieldValues_producesObjectAssignField() {
        SimpleBean src = new SimpleBean(1L, "Alice", 10);
        // value differs
        SimpleBean tgt = new SimpleBean(1L, "Alice", 20);
        List<GraphComparator.Delta> deltas = GraphComparator.compare(src, tgt, idFetcher);
        assertEquals(1, deltas.size());
        GraphComparator.Delta delta = deltas.get(0);
        assertEquals(OBJECT_ASSIGN_FIELD, delta.getCmd());
        assertEquals("value", delta.getFieldName());
        assertEquals(10, delta.getSourceValue());
        assertEquals(20, delta.getTargetValue());
    }

//     @Test
//     void compare_orphanedIdObject_producesObjectOrphan() {
//         SimpleBean orphan = new SimpleBean(99L, "Orphan", 0);
//         SimpleBean srcRoot = new SimpleBean(1L, "Root", 1);
//         srcRoot.child = orphan;
//         SimpleBean tgtRoot = new SimpleBean(1L, "Root", 1);
//         List<GraphComparator.Delta> deltas = GraphComparator.compare(srcRoot, tgtRoot, idFetcher);
//         assertTrue(findDelta(deltas, OBJECT_ORPHAN).isPresent(), "Missing OBJECT_ORPHAN delta for the orphaned bean");
//     }

    @Test
    void compare_complexGraphWithCycles_doesNotInfiniteLoop() {
        SimpleBean a = new SimpleBean(1L, "A", 0);
        SimpleBean b = new SimpleBean(2L, "B", 0);
        a.child = b;
        // cycle
        b.child = a;
        SimpleBean aClone = (SimpleBean) JsonIo.deepCopy(a, null, null);
        List<GraphComparator.Delta> deltas = GraphComparator.compare(a, aClone, idFetcher);
        assertTrue(deltas.isEmpty(), "Cyclic identical graphs should produce no deltas");
    }

    @Test
    void testCustomCollectionThrowsRuntimeException() {
        CustomCollection<Integer> source = new CustomCollection<>(Arrays.asList(1, 2, 3));
        List<Integer> target = Collections.emptyList();
        RuntimeException ex = assertThrows(RuntimeException.class, () -> GraphComparator.compare(source, target, idFetcher), "Expected RuntimeException for unsupported collection type");
        assertTrue(ex.getMessage().contains("Detected custom Collection that does not extend List or Set"), "Exception message should mention unsupported collection type");
    }

    @Test
    void testNullIdFetcherThrowsNullPointerException() {
        List<String> source = Collections.singletonList("a");
        List<String> target = Collections.singletonList("b");
        assertThrows(NullPointerException.class, () -> GraphComparator.compare(source, target, null), "Null ID fetcher must cause NullPointerException");
    }

    @Test
    void testIdFetcherReturnsNullThrowsNullPointerException() {
        GraphComparator.ID flakyIdFetcher = o -> {
            if (o instanceof SimplePojo) {
                SimplePojo pojo = (SimplePojo) o;
                // Return null for the source object (value "x"), non‑null for target ("y")
                return "x".equals(pojo.value) ? null : pojo.value;
            }
            return null;
        };
        SimplePojo src = new SimplePojo("x");
        SimplePojo tgt = new SimplePojo("y");
        assertThrows(NullPointerException.class, () -> GraphComparator.compare(src, tgt, flakyIdFetcher), "ID fetcher returning null should result in NullPointerException");
    }
}