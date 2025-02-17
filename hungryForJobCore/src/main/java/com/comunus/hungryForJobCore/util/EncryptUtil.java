package com.comunus.hungryForJobCore.util;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.security.spec.KeySpec;
import java.util.Base64;

import javax.crypto.Cipher;
import javax.crypto.SecretKey;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.PBEKeySpec;
import javax.crypto.spec.SecretKeySpec;

import org.apache.commons.codec.DecoderException;
import org.apache.commons.codec.binary.Hex;
import org.springframework.stereotype.Component;

import lombok.extern.log4j.Log4j2;

@Log4j2
@Component
public class EncryptUtil {
	
	private static final String SALT = "fa9b8ba73fe30d8dfcf4c59532148522";
	private static final String IV = "a715fed0af06cce82dcc1e69fc832cfe";
	private static final String PASSPHRASE = "thebestsecretkey";
	private static final int KEYSIZE = 256;
	private static final int ITERATIONCOUNT = 1000;
	
	public byte[] encryptRequest(byte[] bytesToEncrypt) {
		try {
			SecretKey key = generateKey(SALT, PASSPHRASE);
			byte[] encrypted = doFinal(Cipher.ENCRYPT_MODE, key, IV, bytesToEncrypt);
			String data = "{\"data\":\""+new String(Base64.getEncoder().encode(encrypted))+"\"}";
    		return data.getBytes();
		} catch (Exception e) {
			log.error("error in encrypt - "+e.getMessage());
		}
		return bytesToEncrypt;
	}
	
	public String encrypt(String inputString) {
		try {
			  byte[] bytesToEncrypt =inputString.getBytes();
			  SecretKey key = generateKey(SALT, PASSPHRASE);
			  byte[] encrypted = doFinal(Cipher.ENCRYPT_MODE, key, IV, bytesToEncrypt);
			  
			  return Base64.getEncoder()
				        .encodeToString(encrypted);
		} catch (Exception e) {
			log.error("error in encrypt - "+e.getMessage());
			new Exception(e.getMessage());
		}
		return null;
	}
	
	public String decrypt(String inputString) {
		try {
			SecretKey key = generateKey(SALT, PASSPHRASE);
			byte[] decrypted = doFinal(Cipher.DECRYPT_MODE, key, IV,  Base64.getDecoder().decode(inputString) );
			 return new String(decrypted);
		} catch (Exception e) {
			log.error("error in decrypt - "+e.getMessage());
			e.printStackTrace();
		}
		return null;
	}
	

	public InputStream decryptResponse(String inputStream) {
		try {
			SecretKey key = generateKey(SALT, PASSPHRASE);
//			log.info(IOUtils.toString(inputStream, StandardCharsets.UTF_8));
			byte[] decrypted = doFinal(Cipher.DECRYPT_MODE, key, IV,  Base64.getDecoder().decode(inputStream) );
			log.info("decrypt105"+new String(decrypted));
			return new ByteArrayInputStream(decrypted);
		} catch (Exception e) {
			log.error("error in decrypt - "+e.getMessage());
			e.printStackTrace();
		}
		return null;
	}

	public SecretKey generateKey(String salt, String passphrase) {
		try {
			SecretKeyFactory factory = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256");
			KeySpec spec = new PBEKeySpec(passphrase.toCharArray(), hex(salt), ITERATIONCOUNT, KEYSIZE);
			return new SecretKeySpec(factory.generateSecret(spec).getEncoded(), "AES");
		} catch (Exception e) {
			log.error("error in generateKey - "+e.getMessage());
		}
		return null;
	}
	
	public byte[] doFinal(int encryptMode, SecretKey key, String iv, byte[] bytes) {
		try {
			Cipher cipher = Cipher.getInstance("AES/CBC/PKCS5Padding");
			cipher.init(encryptMode, key, new IvParameterSpec(hex(iv)));
			return cipher.doFinal(bytes);
		} catch (Exception e) {
			log.error("error in doFinal - "+e.getMessage());			
		}
		return new byte[0];
	}

	private byte[] hex(String str) {
		try {
			return Hex.decodeHex(str.toCharArray());
		} catch (DecoderException e) {
			log.error("error in doFinal - "+e.getMessage());	
		}
		return new byte[0];
	}

	public static void main(String []str) {
		EncryptUtil enc=new EncryptUtil();
		log.info(enc.encrypt("comunus@123"));
		log.info(enc.decrypt("NRTIKq4gKpWnRtxL+wsxbdqkfjkV0qMUrh8dnjQiYXuDx553n0D//1SpRAH+ofWkrOxiT+gB9GlAAKWj6aHFhA=="));
	}
}
