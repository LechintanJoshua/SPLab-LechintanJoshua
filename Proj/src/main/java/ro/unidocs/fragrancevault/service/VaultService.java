package ro.unidocs.fragrancevault.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ro.unidocs.fragrancevault.dto.*;
import ro.unidocs.fragrancevault.factory.ElementFactory;
import ro.unidocs.fragrancevault.model.*;
import ro.unidocs.fragrancevault.persistence.VaultCollectionRepository;
import ro.unidocs.fragrancevault.persistence.VaultGroupRepository;
import ro.unidocs.fragrancevault.visitor.TreeViewVisitor;
import ro.unidocs.fragrancevault.visitor.VaultSummaryVisitor;

import java.util.List;
import java.util.NoSuchElementException;

@Service
public class VaultService {
    private final VaultCollectionRepository collectionRepository;
    private final VaultGroupRepository groupRepository;

    public VaultService(VaultCollectionRepository collectionRepository, VaultGroupRepository groupRepository) {
        this.collectionRepository = collectionRepository;
        this.groupRepository = groupRepository;
    }

    @Transactional(readOnly = true)
    public List<VaultTreeNodeDto> getAllCollections() {
        return this.collectionRepository.findAll().stream()
                .map(c -> new VaultTreeNodeDto(c.getId(), "COLLECTION", c.getName(), "Collection", c.getDescription()))
                .toList();
    }

    @Transactional
    public VaultTreeNodeDto createCollection(CreateCollectionRequest req) {
        if (req.getName() == null || req.getName().isBlank()) {
            throw new IllegalArgumentException("Collection name is required.");
        }
        VaultCollection col = new VaultCollection(req.getName().trim(),
                req.getDescription() != null ? req.getDescription().trim() : "");
        col = this.collectionRepository.saveAndFlush(col);
        return new VaultTreeNodeDto(col.getId(), "COLLECTION", col.getName(), "Collection", col.getDescription());
    }

    @Transactional
    public VaultTreeNodeDto addGroupToCollection(int collectionId, CreateGroupRequest req) {
        VaultCollection col = findCollectionOrThrow(collectionId);
        VaultGroup group = buildGroup(req);
        col.add(group);
        col = this.collectionRepository.saveAndFlush(col);
        VaultElement saved = col.getChildren().get(col.getChildren().size() - 1);
        return toGroupDto((VaultGroup) saved);
    }

    @Transactional
    public VaultTreeNodeDto addGroupToGroup(int parentId, CreateGroupRequest req) {
        VaultGroup parent = findGroupOrThrow(parentId);
        VaultGroup child = buildGroup(req);
        parent.add(child);
        parent = this.groupRepository.saveAndFlush(parent);
        VaultElement saved = parent.getChildren().get(parent.getChildren().size() - 1);
        return toGroupDto((VaultGroup) saved);
    }

    @Transactional
    public VaultTreeNodeDto addElementToGroup(int groupId, CreateElementRequest req) {
        VaultGroup group = findGroupOrThrow(groupId);
        VaultElement leaf = ElementFactory.createLeaf(
                req.getType(), req.getLabel(), req.getValue(), req.getSprays(), req.getAmount());
        group.add(leaf);
        group = this.groupRepository.saveAndFlush(group);
        VaultElement saved = group.getChildren().get(group.getChildren().size() - 1);
        TreeViewVisitor visitor = new TreeViewVisitor();
        saved.accept(visitor);
        return visitor.getRoot();
    }

    @Transactional(readOnly = true)
    public VaultTreeNodeDto viewCollection(int collectionId) {
        VaultCollection col = findCollectionOrThrow(collectionId);
        TreeViewVisitor visitor = new TreeViewVisitor();
        col.accept(visitor);
        return visitor.getRoot();
    }

    @Transactional(readOnly = true)
    public VaultTreeNodeDto viewGroup(int groupId) {
        VaultGroup group = findGroupOrThrow(groupId);
        TreeViewVisitor visitor = new TreeViewVisitor();
        group.accept(visitor);
        return visitor.getRoot();
    }

    @Transactional(readOnly = true)
    public VaultSummaryDto summarizeCollection(int collectionId) {
        VaultCollection col = findCollectionOrThrow(collectionId);
        VaultSummaryVisitor visitor = new VaultSummaryVisitor();
        col.accept(visitor);
        return visitor.getSummary();
    }

    @Transactional(readOnly = true)
    public VaultSummaryDto summarizeGroup(int groupId) {
        VaultGroup group = findGroupOrThrow(groupId);
        VaultSummaryVisitor visitor = new VaultSummaryVisitor();
        group.accept(visitor);
        return visitor.getSummary();
    }

    @Transactional
    public void deleteCollection(int collectionId) {
        VaultCollection col = findCollectionOrThrow(collectionId);
        this.collectionRepository.delete(col);
    }

    @Transactional
    public void deleteElement(int collectionId, int elementId) {
        VaultCollection col = findCollectionOrThrow(collectionId);
        if (!removeRecursive(col.getChildren(), elementId)) {
            throw new NoSuchElementException("Element not found in collection: " + elementId);
        }
        this.collectionRepository.saveAndFlush(col);
    }

    private boolean removeRecursive(List<VaultElement> children, int targetId) {
        for (int i = 0; i < children.size(); i++) {
            VaultElement current = children.get(i);
            if (current.getId() == targetId) {
                children.remove(i);
                return true;
            }
            if (current instanceof VaultGroup g && removeRecursive(g.getChildren(), targetId)) {
                return true;
            }
        }
        return false;
    }

    private VaultGroup buildGroup(CreateGroupRequest req) {
        if (req.getName() == null || req.getName().isBlank()) {
            throw new IllegalArgumentException("Group name is required.");
        }
        String type = (req.getGroupType() == null || req.getGroupType().isBlank())
                ? "GROUP" : req.getGroupType().trim().toUpperCase();
        return new VaultGroup(req.getName().trim(), type);
    }

    private VaultTreeNodeDto toGroupDto(VaultGroup group) {
        return new VaultTreeNodeDto(group.getId(), "GROUP", group.getName(), group.getGroupType(), null);
    }

    private VaultCollection findCollectionOrThrow(int id) {
        return this.collectionRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Collection not found: " + id));
    }

    private VaultGroup findGroupOrThrow(int id) {
        return this.groupRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Group not found: " + id));
    }
}
