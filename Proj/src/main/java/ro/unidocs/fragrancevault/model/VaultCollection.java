package ro.unidocs.fragrancevault.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import ro.unidocs.fragrancevault.visitor.VaultVisitor;

import java.util.ArrayList;
import java.util.List;

@Entity
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
public class VaultCollection {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    private String name;
    private String description;

    @OneToMany(targetEntity = VaultElement.class, cascade = CascadeType.ALL, orphanRemoval = true)
    private List<VaultElement> children = new ArrayList<>();

    public VaultCollection() {
    }

    public VaultCollection(String name, String description) {
        this.name = name;
        this.description = description;
    }

    public int getId() {
        return this.id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getName() {
        return this.name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return this.description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public List<VaultElement> getChildren() {
        return this.children;
    }

    public void setChildren(List<VaultElement> children) {
        this.children = children;
    }

    public void add(VaultElement element) {
        if (element == null) {
            throw new IllegalArgumentException("Element cannot be null.");
        }
        this.children.add(element);
    }

    public void remove(VaultElement element) {
        this.children.remove(element);
    }

    public void accept(VaultVisitor visitor) {
        visitor.visit(this);
        for (VaultElement child : this.children) {
            child.accept(visitor);
        }
    }
}
