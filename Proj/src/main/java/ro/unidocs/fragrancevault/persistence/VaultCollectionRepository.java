package ro.unidocs.fragrancevault.persistence;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import ro.unidocs.fragrancevault.model.VaultCollection;

@Repository
public interface VaultCollectionRepository extends JpaRepository<VaultCollection, Integer> {
}
