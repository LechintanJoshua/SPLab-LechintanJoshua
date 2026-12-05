package ro.unidocs.fragrancevault.visitor;

import ro.unidocs.fragrancevault.dto.VaultSummaryDto;
import ro.unidocs.fragrancevault.model.*;

public class VaultSummaryVisitor implements VaultVisitor {
    private String targetName;
    private double totalValue = 0.0;
    private int totalSprays = 0;
    private int groupCount = 0;
    private int noteCount = 0;
    private int photoCount = 0;
    private int spraySpecCount = 0;
    private int bottleCount = 0;

    @Override
    public void visit(VaultCollection collection) {
        if (this.targetName == null) {
            this.targetName = collection.getName();
        }
    }

    @Override
    public void visit(VaultGroup group) {
        if (this.targetName == null) {
            this.targetName = group.getName();
        }
        this.groupCount++;
    }

    @Override
    public void visit(OlfactoryNote note) {
        this.noteCount++;
    }

    @Override
    public void visit(BottlePhoto photo) {
        this.photoCount++;
    }

    @Override
    public void visit(SpraySpec spraySpec) {
        this.spraySpecCount++;
        this.totalSprays += spraySpec.getSprays();
    }

    @Override
    public void visit(BottleValue bottleValue) {
        this.bottleCount++;
        this.totalValue += bottleValue.getAmount();
    }

    public VaultSummaryDto getSummary() {
        double roundedValue = Math.round(this.totalValue * 100.0) / 100.0;
        return new VaultSummaryDto(
                this.targetName, roundedValue, this.totalSprays,
                this.groupCount, this.noteCount, this.photoCount,
                this.spraySpecCount, this.bottleCount);
    }
}
