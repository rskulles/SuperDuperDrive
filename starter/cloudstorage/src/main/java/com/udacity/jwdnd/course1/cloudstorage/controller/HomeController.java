package com.udacity.jwdnd.course1.cloudstorage.controller;

import com.udacity.jwdnd.course1.cloudstorage.model.Credential;
import com.udacity.jwdnd.course1.cloudstorage.model.User;
import com.udacity.jwdnd.course1.cloudstorage.model.FileUpload;
import com.udacity.jwdnd.course1.cloudstorage.model.Note;
import com.udacity.jwdnd.course1.cloudstorage.services.CredentialService;
import com.udacity.jwdnd.course1.cloudstorage.services.FileUploadService;
import com.udacity.jwdnd.course1.cloudstorage.services.NoteService;
import com.udacity.jwdnd.course1.cloudstorage.services.UserService;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import java.io.IOException;
import java.util.List;

@Controller
@RequestMapping("/home")
public class HomeController {
    private final UserService userService;
    private final FileUploadService fileUploadService;
    private final NoteService noteService;
    private final CredentialService credentialService;

    HomeController(UserService userService, FileUploadService fileUploadService, NoteService noteService, CredentialService credentialService) {
        this.userService = userService;
        this.fileUploadService = fileUploadService;
        this.noteService = noteService;
        this.credentialService = credentialService;
    }

    @GetMapping
    public String getHomeView() {
        return "home";
    }

    private void setError(String what, String operation, Model model, String message) {
        model.addAttribute("error", what+" " + operation+" failed. " + message);
    }

    private void setError(String what, String operation, Model model) {
        setError(what, operation, model, "Please try again.");
    }

    @PostMapping("/file")
    public String uploadFile(Authentication authentication, @RequestParam("fileUpload") MultipartFile file, Model model) {
        if (file.isEmpty()) {
            setError("File", "upload", model, "File is empty.");
            return "result";
        }

        User user = userService.getUser(authentication.getName());
        String fileName = file.getOriginalFilename();

        if (fileUploadService.fileExists(fileName, user.getUserId())) {
            setError("File", "upload", model, "File already exists.");
            return "result";
        }
        try {
            Integer rows =fileUploadService.createFile(new FileUpload(null, fileName, file.getContentType(), String.valueOf(file.getSize()), user.getUserId(), file.getBytes()));
            if(rows<=0){
                setError("File", "upload", model);
            }
        } catch (IOException e) {
            setError("File", "upload", model);
        }
        return "result";
    }

    @GetMapping("/file/delete/{fileId}")
    public String deleteFile(Authentication authentication,@PathVariable Integer fileId, Model model) {
        User user= userService.getUser(authentication.getName());
        if (user != null) {
            int rows = fileUploadService.removeFile(fileId, user.getUserId());
            if (rows <= 0) {
                setError("File", "deletion", model);
            }
        } else {

            setError("File", "deletion", model);
        }
        return "result";
    }

    // Adapted from https://spring.io/guides/gs/uploading-files
    // I adapted it for the byte array and threw ideas at the wall to get it working 100%.
    @GetMapping("/file/view/{fileName:.+}")
    @ResponseBody
    public ResponseEntity<Resource> viewFile(Authentication authentication, @PathVariable String fileName) {
        User user= userService.getUser(authentication.getName());
        if (user != null) {
            FileUpload file= fileUploadService.getFile(fileName, user.getUserId());
            if (file == null) {
                return ResponseEntity.notFound().build();
            }
            return ResponseEntity.ok()
                    .header(HttpHeaders.CONTENT_DISPOSITION,"attachment; filename=\""+file.getFileName()+"\"")
                    .header(HttpHeaders.CONTENT_LENGTH,file.getFileSize())
                    .header(HttpHeaders.CONTENT_TYPE,file.getContentType())
                    .body(new ByteArrayResource(file.getFileData()));

        } else {
            return ResponseEntity.notFound().build();
        }
    }

    @PostMapping("/note")
    public String createOrUpdateNote(Authentication authentication, Note note, Model model) {
        User user = userService.getUser(authentication.getName());
        String operation = "creation";
        if (user != null) {
            int rows = -1;
            if (note.getNoteId() == null) {

                rows = noteService.createNote(new Note(null, note.getNoteTitle(), note.getNoteDescription(), user.getUserId()));
            } else {
                operation = "update";
                rows = noteService.updateNote(new Note(note.getNoteId(), note.getNoteTitle(), note.getNoteDescription(), user.getUserId()));
            }
            if (rows <= 0) {
                setError("Note", operation, model);
            }

        } else {
            setError("Note", operation, model);
        }
        return "result";
    }

    @GetMapping("/note/delete/{noteId}")
    public String deleteNote(@PathVariable Integer noteId, Authentication authentication, Model model) {
        User user = userService.getUser(authentication.getName());
        if (user != null) {
            int rows = noteService.removeNote(noteId, user.getUserId());
            if (rows <= 0) {
                setError("Note", "deletion", model);
            }
        } else {

            setError("Note", "deletion", model);
        }
        return "result";
    }

    @PostMapping("/credential")
    public String createOrUpdateCredential(Authentication authentication, Credential credential, Model model) {
        User user = userService.getUser(authentication.getName());
        String operation = "creation";
        if (user != null) {
            int rows = -1;

            if (credential.getCredentialId() == null) {
                rows = credentialService.createCredential(new Credential(null, credential.getUrl(), credential.getUserName(), null, credential.getPassword(), user.getUserId()));
            } else {
                operation = "update";
                rows = credentialService.updateCredential(new Credential(credential.getCredentialId(), credential.getUrl(), credential.getUserName(), null, credential.getPassword(), user.getUserId()));
            }

            if (rows <= 0) {
                setError("Credential", operation, model);
            }

        } else {
            setError("Credential", operation, model);
        }
        return "result";
    }

    @GetMapping("/credential/delete/{credentialId}")
    public String deleteCredential(@PathVariable Integer credentialId, Authentication authentication, Model model) {
        User user = userService.getUser(authentication.getName());
        if (user != null) {
            int rows = credentialService.removeCredential(credentialId, user.getUserId());
            if (rows < 0) {
                setError("Credential", "deletion", model);
            }
        } else {
            setError("Credential", "deletion", model);
        }
        return "result";
    }

    @ModelAttribute("userFiles")
    public List<FileUpload> userFiles(Authentication authentication) {
        User user = userService.getUser(authentication.getName());
        List<FileUpload> files = null;
        if (user != null) {

            files = fileUploadService.getUserFiles(user.getUserId());
        }
        return files;
    }

    @ModelAttribute("userNotes")
    public List<Note> userNotes(Authentication authentication) {
        User user = userService.getUser(authentication.getName());
        List<Note> notes = null;
        if (user != null) {
            notes = noteService.getNotes(user.getUserId());
        }
        return notes;
    }

    @ModelAttribute("userCredentials")
    public List<Credential> userCredentials(Authentication authentication) {
        User user = userService.getUser(authentication.getName());
        List<Credential> credentials = null;
        if (user != null) {
            credentials = credentialService.getCredentials(user.getUserId());
        }
        return credentials;
    }
}
