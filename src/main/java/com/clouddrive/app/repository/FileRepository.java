package com.clouddrive.app.repository;

import com.clouddrive.app.model.UploadedFile;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface FileRepository extends JpaRepository<UploadedFile, Long> {

    List<UploadedFile> findByUser_Id(Long id);
    List<UploadedFile> findByUser_IdOrderByUploadedAtDesc(Long id);

}
