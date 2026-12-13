package com.college.erp.repository;

import com.college.erp.entity.Announcement;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface AnnouncementRepository
        extends JpaRepository<Announcement, Long> {

    @Override
    Page<Announcement> findAll(Pageable pageable);
}