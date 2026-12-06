package ro.unidocs.fragrancevault.dto;

public class CreateGroupRequest {
    private String name;
    private String groupType;

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getGroupType() { return groupType; }
    public void setGroupType(String groupType) { this.groupType = groupType; }
}
