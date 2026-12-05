package ro.unidocs.fragrancevault.model;

import jakarta.persistence.Entity;

@Entity
public class BottlePhoto extends VaultElement {
    private String imageUrl;
    private String caption;

    public BottlePhoto() {
    }

    public BottlePhoto(String imageUrl, String caption) {
        this.imageUrl = imageUrl;
        this.caption = caption;
    }

    public String getImageUrl() {
        return this.imageUrl;
    }

    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }

    public String getCaption() {
        return this.caption;
    }

    public void setCaption(String caption) {
        this.caption = caption;
    }
}
