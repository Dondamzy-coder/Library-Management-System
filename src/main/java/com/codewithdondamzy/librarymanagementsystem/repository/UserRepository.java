package com.codewithdondamzy.librarymanagementsystem.repository;

import com.codewithdondamzy.librarymanagementsystem.models.Library;
import com.codewithdondamzy.librarymanagementsystem.models.User;
import com.codewithdondamzy.librarymanagementsystem.models.UserMembershipType;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findUserById(Long id);

    Optional<User> findUserByEmailAddress(String emailAddress);


    boolean existsByEmailAddress(String emailAddress);

    Optional<User> findUserByUserName(String userName);

    Optional<User> findUserByUserMembershipType(UserMembershipType userMembershipType);

    Optional<User> findUserByPhoneNumber(String phoneNumber);
}
