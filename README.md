# SE-314 Software Construction - Lab 13: Abstract Data Type

Name: Saniya Hassan
CMS: 518930
Class: BESE 15AB

Problems 1 and 2 of MIT 6.005 Problem Set 2 (Poetic Walks):
<https://ocw.mit.edu/ans7870/6/6.005/s16/psets/ps2/>

`Graph.java` is the interface the course staff provide; its specs and method
signatures are unchanged, and the only thing filled in is `Graph.empty()`.
Problem 1 is the testing strategy and the tests for `Graph<String>`, problem 2
is the same ADT implemented twice, once with a list of edges and once with a
list of vertices. Each implementation documents its abstraction function, its
rep invariant and how it is safe from rep exposure, has a `checkRep`, and
overrides `toString()`.

Eclipse Java project. Sources are in `src/graph`, the tests are in `test/graph`.

| File | What it is |
|------|------------|
| `Graph.java` | the provided ADT interface, with `empty()` implemented |
| `ConcreteEdgesGraph.java` | implementation that keeps a set of vertices and a list of immutable `Edge` objects, plus the `Edge` class |
| `ConcreteVerticesGraph.java` | implementation that keeps a list of mutable `Vertex` objects, each holding the edges that leave it, plus the `Vertex` class |
| `GraphStaticTest.java` | the provided tests for the static `Graph.empty()` |
| `GraphInstanceTest.java` | problem 1: testing strategy and tests for every instance method, written against the `Graph` spec only |
| `ConcreteEdgesGraphTest.java` | runs `GraphInstanceTest` against `ConcreteEdgesGraph` and adds tests for its `toString()` and for `Edge` |
| `ConcreteVerticesGraphTest.java` | runs `GraphInstanceTest` against `ConcreteVerticesGraph` and adds tests for its `toString()` and for `Vertex` |

## Running the tests

Right-click the `test/graph` folder in Eclipse and choose
**Run As > JUnit Test**. All 61 tests should pass.

`GraphStaticTest` and `GraphInstanceTest` include the `testAssertionsEnabled`
test that came with the starter code, so the run needs `-ea` in the VM
arguments. Eclipse adds it to JUnit launch configurations by default.
