package com.udacity.jwdnd.course1.cloudstorage.mapper;

import com.udacity.jwdnd.course1.cloudstorage.model.Note;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface NoteMapper {
    @Select("SELECT * FROM notes where userid = #{userId}")
    List<Note> getUserNotes(Integer userId);

    @Insert("INSERT INTO notes ( notetitle, notedescription, userid) VALUES (#{noteTitle},#{noteDescription},#{userId})")
    @Options(useGeneratedKeys = true, keyProperty = "noteId")
    int insertUserNote(Note note);

    @Update("UPDATE notes SET notetitle = #{noteTitle}, notedescription = #{noteDescription} WHERE noteid = #{noteId} AND userid = #{userId}")
    int updateUserNote(Note note);

    @Delete("DELETE FROM notes WHERE noteid = #{noteId} and userid = #{userId}")
    int deleteUserNote(Integer noteId, Integer userId);
}
