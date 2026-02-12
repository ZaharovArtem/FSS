package com.ss.fss.repository;

import com.ss.fss.entity.FileMetadata;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface FileMetadataRepo extends JpaRepository<FileMetadata, Long> {
}
