package ro.unidocs.fragrancevault.model;

import jakarta.persistence.Entity;
import ro.unidocs.fragrancevault.visitor.VaultVisitor;

@Entity
public class SpraySpec extends VaultElement {
    private String fragranceName;
    private int sprays;

    public SpraySpec() {
    }

    public SpraySpec(String fragranceName, int sprays) {
        this.fragranceName = fragranceName;
        this.sprays = sprays;
    }

    public String getFragranceName() {
        return this.fragranceName;
    }

    public void setFragranceName(String fragranceName) {
        this.fragranceName = fragranceName;
    }

    public int getSprays() {
        return this.sprays;
    }

    public void setSprays(int sprays) {
        this.sprays = sprays;
    }

    @Override
    public void accept(VaultVisitor visitor) {
        visitor.visit(this);
    }
}
