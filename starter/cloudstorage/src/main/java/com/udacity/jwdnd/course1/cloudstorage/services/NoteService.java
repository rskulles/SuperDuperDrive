package com.udacity.jwdnd.course1.cloudstorage.services;

import com.udacity.jwdnd.course1.cloudstorage.mapper.NoteMapper;
import com.udacity.jwdnd.course1.cloudstorage.model.Note;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class NoteService {
    private final NoteMapper noteMapper;

    public NoteService(NoteMapper noteMapper) {
        this.noteMapper = noteMapper;
    }

    public List<Note> getNotes(Integer userId){
        return noteMapper.getUserNotes(userId);
    }

    public int createNote(Note note){
        return noteMapper.insertUserNote(note);
    }

    public int updateNote(Note note){
        return noteMapper.updateUserNote(note);
    }

    public int removeNote(Integer noteId , Integer userId){
        return noteMapper.deleteUserNote(noteId,userId);
    }
}
