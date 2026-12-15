package org.example.demoForTypeErasing;

import java.util.List;

public class Holder {
    private List<String> concrete;   // конкретный аргумент
    private List<?> wildcard;        // wildcard
    private List<Integer> ints;      // ещё один конкретный

    public List<String> getConcrete() { return concrete; }
    public List<?> getWildcard() { return wildcard; }
    public List<Integer> getInts() { return ints; }
}
