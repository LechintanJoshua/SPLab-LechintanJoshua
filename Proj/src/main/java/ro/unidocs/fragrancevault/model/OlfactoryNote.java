package ro.unidocs.fragrancevault.model;

import jakarta.persistence.Entity;
import ro.unidocs.fragrancevault.visitor.VaultVisitor;

@Entity
public class OlfactoryNote extends VaultElement {
    private String text;

    public OlfactoryNote() {
    }

    public OlfactoryNote(String text) {
        this.text = text;
    }

    public String getText() {
        return this.text;
    }

    public void setText(String text) {
        this.text = text;
    }

    @Override
    public void accept(VaultVisitor visitor) {
        visitor.visit(this);
    }
}
