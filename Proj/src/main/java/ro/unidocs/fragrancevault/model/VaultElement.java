package ro.unidocs.fragrancevault.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import ro.unidocs.fragrancevault.visitor.VaultVisitor;

@Entity
@Inheritance(strategy = InheritanceType.JOINED)
public abstract class VaultElement {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    @Transient
    @JsonIgnore
    private VaultElement parent = null;

    public VaultElement() {
    }

    public int getId() {
        return this.id;
    }

    public void setId(int id) {
        this.id = id;
    }

    @JsonIgnore
    public VaultElement getParent() {
        return this.parent;
    }

    public void setParent(VaultElement parent) {
        this.parent = parent;
    }

    public void add(VaultElement element) {
        throw new UnsupportedOperationException("Cannot add child to a leaf element.");
    }

    public void remove(VaultElement element) {
        throw new UnsupportedOperationException("Cannot remove child from a leaf element.");
    }

    public VaultElement get(int index) {
        throw new UnsupportedOperationException("Cannot get child from a leaf element.");
    }

    public abstract void accept(VaultVisitor visitor);
}
