package ro.unidocs.fragrancevault.factory;

import ro.unidocs.fragrancevault.model.*;

public class ElementFactory {

    public static VaultElement createLeaf(String type, String label, String value, Integer sprays, Double amount) {
        if (type == null || type.isBlank()) {
            throw new IllegalArgumentException("Element type is required.");
        }

        return switch (type.trim().toUpperCase()) {
            case "NOTE" -> {
                if (value == null || value.isBlank()) {
                    throw new IllegalArgumentException("Note text is required.");
                }
                yield new OlfactoryNote(value.trim());
            }
            case "PHOTO" -> {
                if (value == null || value.isBlank()) {
                    throw new IllegalArgumentException("Image URL is required.");
                }
                yield new BottlePhoto(value.trim(), label != null ? label.trim() : "");
            }
            case "SPRAYS" -> {
                if (sprays == null || sprays < 0) {
                    throw new IllegalArgumentException("Valid spray count is required.");
                }
                yield new SpraySpec(label != null ? label.trim() : "Fragrance", sprays);
            }
            case "VALUE" -> {
                if (amount == null || amount < 0) {
                    throw new IllegalArgumentException("Valid bottle value is required.");
                }
                yield new BottleValue(label != null ? label.trim() : "Fragrance", amount);
            }
            default -> throw new IllegalArgumentException("Unknown element type: " + type);
        };
    }
}
