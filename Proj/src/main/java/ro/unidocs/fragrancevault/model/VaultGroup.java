package ro.unidocs.fragrancevault.model;

import jakarta.persistence.*;
import ro.unidocs.fragrancevault.visitor.VaultVisitor;

import java.util.ArrayList;
import java.util.List;

@Entity
public class VaultGroup extends VaultElement {
    private String name;
    private String groupType;

    @OneToMany(targetEntity = VaultElement.class, cascade = CascadeType.ALL, orphanRemoval = true)
    private List<VaultElement> children = new ArrayList<>();

    public VaultGroup() {
    }

    public VaultGroup(String name, String groupType) {
        this.name = name;
        this.groupType = groupType;
    }

    public String getName() {
        return this.name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getGroupType() {
        return this.groupType;
    }

    public void setGroupType(String groupType) {
        this.groupType = groupType;
    }

    public List<VaultElement> getChildren() {
        return this.children;
    }

    public void setChildren(List<VaultElement> children) {
        this.children = children;
    }

    @Override
    public void add(VaultElement element) {
        if (element == null) {
            throw new IllegalArgumentException("Element cannot be null.");
        }
        if (element == this || element.getParent() != null) {
            throw new UnsupportedOperationException("Element already belongs to another group.");
        }
        this.children.add(element);
        element.setParent(this);
    }

    @Override
    public void remove(VaultElement element) {
        if (element == null) {
            throw new IllegalArgumentException("Element cannot be null.");
        }
        if (this.children.remove(element)) {
            element.setParent(null);
        }
    }

    @Override
    public VaultElement get(int index) {
        if (index < 0 || index >= this.children.size()) {
            throw new IllegalArgumentException("Index out of bounds.");
        }
        return this.children.get(index);
    }

    @Override
    public void accept(VaultVisitor visitor) {
        visitor.visit(this);
        for (VaultElement child : this.children) {
            child.accept(visitor);
        }
    }
}
