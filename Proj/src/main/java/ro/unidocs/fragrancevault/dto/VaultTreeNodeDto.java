package ro.unidocs.fragrancevault.dto;

import java.util.ArrayList;
import java.util.List;

public class VaultTreeNodeDto {
    private int id;
    private String nodeType;
    private String title;
    private String subtitle;
    private String detail;
    private String imageUrl;
    private Integer sprays;
    private Double amount;
    private List<VaultTreeNodeDto> children = new ArrayList<>();

    public VaultTreeNodeDto() {
    }

    public VaultTreeNodeDto(int id, String nodeType, String title, String subtitle, String detail) {
        this.id = id;
        this.nodeType = nodeType;
        this.title = title;
        this.subtitle = subtitle;
        this.detail = detail;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getNodeType() { return nodeType; }
    public void setNodeType(String nodeType) { this.nodeType = nodeType; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getSubtitle() { return subtitle; }
    public void setSubtitle(String subtitle) { this.subtitle = subtitle; }
    public String getDetail() { return detail; }
    public void setDetail(String detail) { this.detail = detail; }
    public String getImageUrl() { return imageUrl; }
    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }
    public Integer getSprays() { return sprays; }
    public void setSprays(Integer sprays) { this.sprays = sprays; }
    public Double getAmount() { return amount; }
    public void setAmount(Double amount) { this.amount = amount; }
    public List<VaultTreeNodeDto> getChildren() { return children; }
    public void addChild(VaultTreeNodeDto child) { this.children.add(child); }
}
