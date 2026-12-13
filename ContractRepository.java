package com.contractiq.repository;

import com.contractiq.entity.Contract;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.LocalDate;
import java.util.List;

public interface ContractRepository extends JpaRepository<Contract, Long> {
    List<Contract> findByExpiryDateBefore(LocalDate date);
    List<Contract> findByStatus(Contract.Status status);
}