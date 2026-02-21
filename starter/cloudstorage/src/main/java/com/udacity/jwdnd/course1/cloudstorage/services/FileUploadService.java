package com.udacity.jwdnd.course1.cloudstorage.services;

import com.udacity.jwdnd.course1.cloudstorage.mapper.FileMapper;
import com.udacity.jwdnd.course1.cloudstorage.model.FileUpload;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class FileUploadService {
    private final FileMapper fileMapper;

    public FileUploadService(FileMapper fileMapper) {
        this.fileMapper = fileMapper;
    }

    public List<FileUpload> getUserFiles(Integer userId) {
        return fileMapper.getFiles(userId);
    }

    public boolean fileExists(String fileName, Integer userId) {
        FileUpload upload = fileMapper.getFile(fileName, userId);
        return upload != null;
    }

    public Integer createFile(FileUpload fileUpload) {
        return fileMapper.insertFile(fileUpload);
    }

    public Integer removeFile(Integer fileId, Integer userId) {
       return fileMapper.deleteFile(fileId,userId);
    }

    public FileUpload getFile(String fileName, Integer userId) {
        return fileMapper.getFile(fileName,userId);
    }

}
