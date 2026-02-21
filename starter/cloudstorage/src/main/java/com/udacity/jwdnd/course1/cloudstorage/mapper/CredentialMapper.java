package com.udacity.jwdnd.course1.cloudstorage.mapper;

import com.udacity.jwdnd.course1.cloudstorage.model.Credential;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface CredentialMapper {
    @Insert("INSERT INTO credentials ( url, username, key, password, userid) VALUES (#{url}, #{userName}, #{key}, #{password}, #{userId})")
    @Options(useGeneratedKeys = true,keyProperty="credentialId")
    Integer createCredential(Credential credential);

    @Update("UPDATE credentials SET url = #{url}, username= #{userName}, password= #{password} WHERE credentialid = #{credentialId} AND userid=#{userId}")
    Integer updateCredential(Credential credential);

    @Delete("DELETE  FROM credentials WHERE credentialid = #{credentialId} AND userid = #{userId}")
    Integer deleteCredential(Integer credentialId, Integer userId);

    @Select("SELECT * FROM credentials WHERE userid = #{userId}")
    List<Credential> getCredentials(Integer userId);

    @Select("SELECT key FROM credentials WHERE credentialid= #{credentialId} AND userid = #{userId}")
    String getCredentialKey(Integer credentialId, Integer userId);
}
