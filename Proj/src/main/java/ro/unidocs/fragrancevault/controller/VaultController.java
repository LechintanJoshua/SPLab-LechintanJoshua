package ro.unidocs.fragrancevault.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import ro.unidocs.fragrancevault.dto.*;
import ro.unidocs.fragrancevault.service.VaultService;

import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;

@RestController
@RequestMapping("/api")
public class VaultController {
    private final VaultService vaultService;

    public VaultController(VaultService vaultService) {
        this.vaultService = vaultService;
    }

    @GetMapping("/collections")
    public ResponseEntity<List<VaultTreeNodeDto>> getCollections() {
        return ResponseEntity.ok(this.vaultService.getAllCollections());
    }

    @PostMapping("/collections")
    public ResponseEntity<VaultTreeNodeDto> createCollection(@RequestBody CreateCollectionRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(this.vaultService.createCollection(request));
    }

    @PostMapping("/collections/{collectionId}/groups")
    public ResponseEntity<VaultTreeNodeDto> addGroupToCollection(
            @PathVariable int collectionId, @RequestBody CreateGroupRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(this.vaultService.addGroupToCollection(collectionId, request));
    }

    @PostMapping("/groups/{parentId}/groups")
    public ResponseEntity<VaultTreeNodeDto> addGroupToGroup(
            @PathVariable int parentId, @RequestBody CreateGroupRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(this.vaultService.addGroupToGroup(parentId, request));
    }

    @PostMapping("/groups/{groupId}/elements")
    public ResponseEntity<VaultTreeNodeDto> addElementToGroup(
            @PathVariable int groupId, @RequestBody CreateElementRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(this.vaultService.addElementToGroup(groupId, request));
    }

    @GetMapping("/collections/{collectionId}/view")
    public ResponseEntity<VaultTreeNodeDto> viewCollection(@PathVariable int collectionId) {
        return ResponseEntity.ok(this.vaultService.viewCollection(collectionId));
    }

    @GetMapping("/groups/{groupId}/view")
    public ResponseEntity<VaultTreeNodeDto> viewGroup(@PathVariable int groupId) {
        return ResponseEntity.ok(this.vaultService.viewGroup(groupId));
    }

    @GetMapping("/collections/{collectionId}/summary")
    public ResponseEntity<VaultSummaryDto> summarizeCollection(@PathVariable int collectionId) {
        return ResponseEntity.ok(this.vaultService.summarizeCollection(collectionId));
    }

    @GetMapping("/groups/{groupId}/summary")
    public ResponseEntity<VaultSummaryDto> summarizeGroup(@PathVariable int groupId) {
        return ResponseEntity.ok(this.vaultService.summarizeGroup(groupId));
    }

    @DeleteMapping("/collections/{collectionId}")
    public ResponseEntity<Void> deleteCollection(@PathVariable int collectionId) {
        this.vaultService.deleteCollection(collectionId);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/collections/{collectionId}/elements/{elementId}")
    public ResponseEntity<Void> deleteElement(@PathVariable int collectionId, @PathVariable int elementId) {
        this.vaultService.deleteElement(collectionId, elementId);
        return ResponseEntity.noContent().build();
    }

    @ExceptionHandler(NoSuchElementException.class)
    public ResponseEntity<Map<String, String>> handleNotFound(NoSuchElementException ex) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error", ex.getMessage()));
    }

    @ExceptionHandler({IllegalArgumentException.class, UnsupportedOperationException.class})
    public ResponseEntity<Map<String, String>> handleBadRequest(RuntimeException ex) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of("error", ex.getMessage()));
    }
}
