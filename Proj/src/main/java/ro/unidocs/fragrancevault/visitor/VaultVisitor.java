package ro.unidocs.fragrancevault.visitor;

import ro.unidocs.fragrancevault.model.*;

public interface VaultVisitor {
    void visit(VaultCollection collection);
    void visit(VaultGroup group);
    void visit(OlfactoryNote note);
    void visit(BottlePhoto photo);
    void visit(SpraySpec spraySpec);
    void visit(BottleValue bottleValue);
}
