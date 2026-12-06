package ro.unidocs.fragrancevault.dto;

public class CreateElementRequest {
    private String type;
    private String label;
    private String value;
    private Integer sprays;
    private Double amount;

    public String getType() { return type; }
    public void setType(String type) { this.type = type; }
    public String getLabel() { return label; }
    public void setLabel(String label) { this.label = label; }
    public String getValue() { return value; }
    public void setValue(String value) { this.value = value; }
    public Integer getSprays() { return sprays; }
    public void setSprays(Integer sprays) { this.sprays = sprays; }
    public Double getAmount() { return amount; }
    public void setAmount(Double amount) { this.amount = amount; }
}
