package com.ss.fss.service;

import com.ss.fss.entity.FileMetadata;
import com.ss.fss.exception.Except4Support;
import com.ss.fss.exception.ExceptDb;
import com.ss.fss.repository.FileMetadataRepo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.util.*;
import java.util.logging.Logger;

@Service
public class FileService {

    @Autowired
    private FileMetadataRepo fileRepo;

    @Value("${file.upload-dir}")
    private String UPLOAD_DIR;

    public Map<String, Object> saveFileProcess(MultipartFile[] files) {
        List<FileMetadata> resultList = new ArrayList<>();
        for (MultipartFile file : files) {
            try {
                String storedFileName = UUID.randomUUID() + "_" + file.getOriginalFilename();
                byte[] fileContent;
                try {
                    fileContent = file.getBytes();
                } catch (IOException e) {
                    throw new Except4Support("ErrFileService01", "Cannot get file file content", e);
                }
                saveFileToDirectory(fileContent, storedFileName);
                FileMetadata fileMetadata = new FileMetadata(file.getOriginalFilename(), storedFileName, file.getSize(), file.getContentType(), LocalDateTime.now());
                saveFile(fileMetadata);
                resultList.add(fileMetadata);
            } catch (Except4Support e) {
                Logger.getLogger(getClass().getName()).severe("[--FILE UPLOAD ERROR--] " + e.getMessage4User() + " | cause: " + e.getCause());
            }
        }
        Map<String, Object> response = new HashMap<>();
        response.put("message", "Сохранение выполнено. " + resultList.size() + " из " + files.length + " файлов");
        return response;
    }

    private void saveFileToDirectory(byte[] fileContent, String storedFileName) throws Except4Support{
        try {
            Path dirPath = Path.of(UPLOAD_DIR);
            if (!Files.exists(dirPath)) {
                Files.createDirectories(dirPath);
            }
            Path filePath = dirPath.resolve(storedFileName);
            Files.write(filePath, fileContent);
            File file = filePath.toFile();
            file.setReadable(true, false);
            file.setWritable(true, false);
        } catch (IOException e) {
            throw new Except4Support("ErrFileService02", "Cannot save file to directory '" + UPLOAD_DIR + "'", e);
        }
    }


    public Path getFilePath(FileMetadata fileMetadata) {
        return Paths.get(UPLOAD_DIR).resolve(fileMetadata.getStoredFileName());
    }

    @Transactional
    public Optional<FileMetadata> findFileById(Long id){
        try{
            return fileRepo.findById(id);
        }catch (Exception e){
            throw new ExceptDb("ErrFileService03", "Cannot find file by id =  '" + id + "'", e);
        }
    }

    @Transactional
    public List<FileMetadata> findAllFile(){
        try{
            return fileRepo.findAll();
        }catch (Exception e){
            throw new ExceptDb("ErrFileService04", "Cannot find files", e);
        }
    }

    @Transactional
    public void saveFile(FileMetadata fileMetadata) throws ExceptDb{
        try{
            if (fileMetadata != null)
                fileRepo.save(fileMetadata);
        }catch (Exception e){
            throw new ExceptDb("ErrFileService05", "Cannot save file", e);
        }
    }

    public Map<Long, String> deleteFilesProcess(List<Long> ids) {
        Map<Long, String> result = new HashMap<>();
        Logger logger = Logger.getLogger(getClass().getName());
        for (Long id : ids) {
            Optional<FileMetadata> fileOpt = Optional.empty();
            try {
                fileOpt = fileRepo.findById(id);
            }catch (ExceptDb e){
                String msg = "ErrFileService06 error find file from database: " + e.getMessage();
                result.put(id, msg);
                logger.severe("[FIND FILE] " + msg + " | id: " + id);
            }
            if (fileOpt.isEmpty()) {
                result.put(id, "not found");
                continue;
            }
            FileMetadata file = fileOpt.get();
            Path filePath = Path.of(UPLOAD_DIR).resolve(file.getStoredFileName());
            try {
                if (Files.exists(filePath) && Files.isRegularFile(filePath)) {
                    Files.delete(filePath);
                } else {
                    result.put(id, "ErrFileService07 file not found on disk");
                    logger.warning("[FIND FILE] File not found on disk for id " + id);
                }
            } catch (IOException e) {
                String msg = "ErrFileService08 error deleting file: " + e.getMessage();
                result.put(id, msg);
                logger.severe("[DELETE FILE] " + msg + " | id: " + id);
                continue;
            }
            try {
                deleteFileById(id);
                result.put(id, "deleted");
            } catch (ExceptDb e) {
                String msg = "ErrFileService09 error deleting from database: " + e.getMessage();
                result.put(id, msg);
                logger.severe("[DELETE FILE] " + msg + " | id: " + id);
            }
        }
        return result;
    }

    @Transactional
    public void deleteFileById(Long id) throws ExceptDb{
        try {
            fileRepo.deleteById(id);
        } catch (Exception e) {
            throw new ExceptDb("ErrFileService10", "Cannot delete file by id = '" + id + "'", e);
        }
    }
}
