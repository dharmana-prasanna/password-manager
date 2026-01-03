package com.passwordmanager.repository;

import com.passwordmanager.model.Keyset;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface KeysetRepository extends JpaRepository<Keyset, Long> {
    List<Keyset> findByUserId(Long userId);
    Optional<Keyset> findByUserIdAndIsPrimaryTrue(Long userId);
}
