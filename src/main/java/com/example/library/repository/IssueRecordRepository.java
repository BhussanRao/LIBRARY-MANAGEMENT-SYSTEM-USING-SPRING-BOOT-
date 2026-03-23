package com.example.library.repository;

import com.example.library.entity.IssueRecord;
import com.example.library.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface IssueRecordRepository extends JpaRepository<IssueRecord, Long> {
    List<IssueRecord> findByUser(User user);
    List<IssueRecord> findByIsReturnedFalse();
}
