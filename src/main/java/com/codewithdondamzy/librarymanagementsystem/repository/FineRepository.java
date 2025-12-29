package com.codewithdondamzy.librarymanagementsystem.repository;

import com.codewithdondamzy.librarymanagementsystem.models.Fine;
import com.codewithdondamzy.librarymanagementsystem.models.FineStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface FineRepository extends JpaRepository<Fine, Long> {
  Optional<Fine> findById(Long fineId);

  List<Fine> findByUserUserNameAndFineStatus(String user_userName, FineStatus fineStatus);

  Fine findFineByFineId(Long fineId);

}
