package ro.unidocs.fragrancevault.persistence;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import ro.unidocs.fragrancevault.model.VaultGroup;

@Repository
public interface VaultGroupRepository extends JpaRepository<VaultGroup, Integer> {
}
