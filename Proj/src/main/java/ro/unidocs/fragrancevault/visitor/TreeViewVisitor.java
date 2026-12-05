package ro.unidocs.fragrancevault.visitor;

import ro.unidocs.fragrancevault.dto.VaultTreeNodeDto;
import ro.unidocs.fragrancevault.model.*;

import java.util.ArrayDeque;
import java.util.Deque;

public class TreeViewVisitor implements VaultVisitor {
    private static class Frame {
        final VaultTreeNodeDto dto;
        int remainingChildren;

        Frame(VaultTreeNodeDto dto, int remainingChildren) {
            this.dto = dto;
            this.remainingChildren = remainingChildren;
        }
    }

    private final Deque<Frame> stack = new ArrayDeque<>();
    private VaultTreeNodeDto root;

    public VaultTreeNodeDto getRoot() {
        return this.root;
    }

    private void attachNode(VaultTreeNodeDto dto, int childCount) {
        if (this.stack.isEmpty()) {
            this.root = dto;
        } else {
            Frame parent = this.stack.peek();
            parent.dto.addChild(dto);
            parent.remainingChildren--;
            if (parent.remainingChildren == 0) {
                this.stack.pop();
            }
        }
        if (childCount > 0) {
            this.stack.push(new Frame(dto, childCount));
        }
    }

    @Override
    public void visit(VaultCollection collection) {
        VaultTreeNodeDto dto = new VaultTreeNodeDto(
                collection.getId(), "COLLECTION", collection.getName(), "Collection", collection.getDescription());
        attachNode(dto, collection.getChildren().size());
    }

    @Override
    public void visit(VaultGroup group) {
        VaultTreeNodeDto dto = new VaultTreeNodeDto(
                group.getId(), "GROUP", group.getName(), group.getGroupType(), null);
        attachNode(dto, group.getChildren().size());
    }

    @Override
    public void visit(OlfactoryNote note) {
        VaultTreeNodeDto dto = new VaultTreeNodeDto(
                note.getId(), "NOTE", "Olfactory Note", "Note", note.getText());
        attachNode(dto, 0);
    }

    @Override
    public void visit(BottlePhoto photo) {
        VaultTreeNodeDto dto = new VaultTreeNodeDto(
                photo.getId(), "PHOTO", photo.getCaption(), "Bottle Photo", photo.getImageUrl());
        dto.setImageUrl(photo.getImageUrl());
        attachNode(dto, 0);
    }

    @Override
    public void visit(SpraySpec spraySpec) {
        VaultTreeNodeDto dto = new VaultTreeNodeDto(
                spraySpec.getId(), "SPRAYS", spraySpec.getFragranceName(), "Sprays",
                spraySpec.getSprays() + " sprays");
        dto.setSprays(spraySpec.getSprays());
        attachNode(dto, 0);
    }

    @Override
    public void visit(BottleValue bottleValue) {
        VaultTreeNodeDto dto = new VaultTreeNodeDto(
                bottleValue.getId(), "VALUE", bottleValue.getFragranceName(), "Bottle Value",
                String.format("$%.2f", bottleValue.getAmount()));
        dto.setAmount(bottleValue.getAmount());
        attachNode(dto, 0);
    }
}
