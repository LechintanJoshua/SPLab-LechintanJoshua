package ro.unidocs.fragrancevault.dto;

public class VaultSummaryDto {
    private String targetName;
    private double totalValue;
    private int totalSprays;
    private int groupCount;
    private int noteCount;
    private int photoCount;
    private int spraySpecCount;
    private int bottleCount;

    public VaultSummaryDto(String targetName, double totalValue, int totalSprays,
                           int groupCount, int noteCount, int photoCount,
                           int spraySpecCount, int bottleCount) {
        this.targetName = targetName;
        this.totalValue = totalValue;
        this.totalSprays = totalSprays;
        this.groupCount = groupCount;
        this.noteCount = noteCount;
        this.photoCount = photoCount;
        this.spraySpecCount = spraySpecCount;
        this.bottleCount = bottleCount;
    }

    public String getTargetName() { return targetName; }
    public double getTotalValue() { return totalValue; }
    public int getTotalSprays() { return totalSprays; }
    public int getGroupCount() { return groupCount; }
    public int getNoteCount() { return noteCount; }
    public int getPhotoCount() { return photoCount; }
    public int getSpraySpecCount() { return spraySpecCount; }
    public int getBottleCount() { return bottleCount; }
}
