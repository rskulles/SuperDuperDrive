package com.udacity.jwdnd.course1.cloudstorage.mapper;

import com.udacity.jwdnd.course1.cloudstorage.model.FileUpload;
import org.apache.ibatis.annotations.*;
import java.util.List;

@Mapper
public interface FileMapper {
    @Select("SELECT fileid, filename, contenttype, filesize, userid, '{}' from files where userid=#{userId}")
    List<FileUpload> getFiles(Integer userId);

    @Select("SELECT * from files  where filename=#{fileName} and userid=#{userId} LIMIT 1")
    FileUpload getFile(String fileName, Integer userId);

    @Insert("INSERT INTO files ( filename, contenttype, filesize, userid, filedata) VALUES(#{fileName},#{contentType},#{fileSize},#{userId},#{fileData})")
    @Options(useGeneratedKeys = true,keyProperty = "fileId" )
    int insertFile(FileUpload fileUpload);

    @Delete("DELETE FROM files where fileid = #{fileId} and userid = #{userId}")
    int deleteFile(Integer fileId, Integer userId);
}
