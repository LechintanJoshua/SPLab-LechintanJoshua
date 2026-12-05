package ro.unidocs.fragrancevault.model;

import jakarta.persistence.Entity;
import ro.unidocs.fragrancevault.visitor.VaultVisitor;

@Entity
public class BottleValue extends VaultElement {
    private String fragranceName;
    private double amount;

    public BottleValue() {
    }

    public BottleValue(String fragranceName, double amount) {
        this.fragranceName = fragranceName;
        this.amount = amount;
    }

    public String getFragranceName() {
        return this.fragranceName;
    }

    public void setFragranceName(String fragranceName) {
        this.fragranceName = fragranceName;
    }

    public double getAmount() {
        return this.amount;
    }

    public void setAmount(double amount) {
        this.amount = amount;
    }

    @Override
    public void accept(VaultVisitor visitor) {
        visitor.visit(this);
    }
}
