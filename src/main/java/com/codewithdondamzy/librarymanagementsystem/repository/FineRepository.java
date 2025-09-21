package com.codewithdondamzy.librarymanagementsystem.repository;

import com.codewithdondamzy.librarymanagementsystem.models.Fine;
import org.springframework.data.jpa.repository.JpaRepository;

public interface FineRepository extends JpaRepository<Fine, Long> {
  Fine  findById(long fineId);
}
