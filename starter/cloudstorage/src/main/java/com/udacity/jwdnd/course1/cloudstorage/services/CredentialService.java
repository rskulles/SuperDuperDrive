package com.udacity.jwdnd.course1.cloudstorage.services;

import com.udacity.jwdnd.course1.cloudstorage.mapper.CredentialMapper;
import com.udacity.jwdnd.course1.cloudstorage.model.Credential;
import org.springframework.stereotype.Service;

import java.security.SecureRandom;
import java.util.Base64;
import java.util.List;

@Service
public class CredentialService {
    private final CredentialMapper credentialMapper;
    private final EncryptionService encryptionService;

    CredentialService(EncryptionService encryptionService, CredentialMapper credentialMapper) {
        this.encryptionService = encryptionService;
        this.credentialMapper = credentialMapper;
    }

    public List<Credential> getCredentials(Integer userId) {
        List<Credential> credentials = credentialMapper.getCredentials(userId);
        for (Credential credential : credentials) {
            String encryptedPassword = credential.getPassword();
            String key = credential.getKey();
            credential.setClearTextPassword(encryptionService.decryptValue(encryptedPassword, key));
            credential.setKey(null);
        }
        return credentials;
    }

    public Integer createCredential(Credential credential) {
        credential.setKey(createKey());
        String encryptedPassword = encryptionService.encryptValue(credential.getPassword(), credential.getKey());
        credential.setPassword(encryptedPassword);
        return credentialMapper.createCredential(credential);
    }

    public Integer updateCredential(Credential credential) {
        String key = credentialMapper.getCredentialKey(credential.getCredentialId(), credential.getUserId());
        if (key == null) {
            return -1;
        }
        String plainText = credential.getPassword();
        credential.setPassword(encryptionService.encryptValue(plainText, key));
        return credentialMapper.updateCredential(credential);
    }

    public Integer removeCredential(Integer credentialId, Integer userId) {
        return credentialMapper.deleteCredential(credentialId, userId);
    }

    private String createKey() {
        SecureRandom random = new SecureRandom();
        byte[] key = new byte[16];
        random.nextBytes(key);
        return Base64.getEncoder().encodeToString(key);
    }

}
