package com.contractiq.repository;

import com.contractiq.entity.ContractChunk;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ContractChunkRepository extends JpaRepository<ContractChunk, Long> {
    List<ContractChunk> findByContract_IdOrderByChunkIndexAsc(Long contractId);
}
