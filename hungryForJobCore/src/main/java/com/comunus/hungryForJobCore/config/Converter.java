package com.comunus.hungryForJobCore.config;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.security.spec.KeySpec;
import java.util.Base64;

import javax.servlet.http.HttpServletRequest;

import org.apache.commons.codec.DecoderException;
import org.apache.commons.codec.binary.Hex;
import org.apache.commons.io.IOUtils;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpInputMessage;
import org.springframework.http.HttpOutputMessage;
import org.springframework.http.MediaType;
import org.springframework.http.converter.AbstractHttpMessageConverter;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.http.converter.HttpMessageNotWritableException;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import com.comunus.hungryForJobCore.model.RequestWrapper;
import com.comunus.hungryForJobCore.util.EncryptUtil;
import com.fasterxml.jackson.databind.ObjectMapper;

import lombok.extern.log4j.Log4j2;

@Component
@Log4j2
@SuppressWarnings("all")
public class Converter extends AbstractHttpMessageConverter<Object> {

	private static final Charset DEFAULT_CHARSET = Charset.forName(StandardCharsets.UTF_8.name());
	private static final String SECUREHEADERKEY = "securepayload";
			
	@Autowired
	private ObjectMapper objectMapper;
	
	@Autowired
	private EncryptUtil encryptUtil;
	
	
	public Converter() {
		super(MediaType.APPLICATION_JSON, new MediaType("application", "*+json", DEFAULT_CHARSET));
		}

	@Override
	protected boolean supports(Class<?> clazz) {
		return true;
	}

	@Override
	protected Object readInternal(Class<? extends Object> clazz, HttpInputMessage inputMessage)
			throws IOException, HttpMessageNotReadableException {
		HttpServletRequest httpRequest = ((ServletRequestAttributes) RequestContextHolder.currentRequestAttributes()).getRequest();
		if(httpRequest.getHeader(SECUREHEADERKEY) != null && "true".equalsIgnoreCase(httpRequest.getHeader(SECUREHEADERKEY))) {
			RequestWrapper r = objectMapper.readValue(inputMessage.getBody(), RequestWrapper.class);
			log.info(r);
			return objectMapper.readValue(encryptUtil.decryptResponse(r.getData()), clazz);
		} else {
			log.info("read else");
			return objectMapper.readValue(inputMessage.getBody(), clazz);
		}
	}

	@Override
	protected void writeInternal(Object o, HttpOutputMessage outputMessage)
			throws IOException, HttpMessageNotWritableException {
		HttpServletRequest httpRequest = ((ServletRequestAttributes) RequestContextHolder.currentRequestAttributes()).getRequest();
		if(httpRequest.getHeader(SECUREHEADERKEY) != null && "true".equalsIgnoreCase(httpRequest.getHeader(SECUREHEADERKEY))) {
			{
			   log.info("write if");
			   outputMessage.getBody().write(encryptUtil.encryptRequest(objectMapper.writeValueAsBytes(o)));
			}
			
		} else {
			log.info("write else");
			outputMessage.getBody().write(objectMapper.writeValueAsBytes(o));
			
		}
	}

	public static void main(String[] args) {
		Converter c = new Converter();
		String s = "{\r\n"
				+ "  \"data\": \"string\"\r\n"
				+ "}";
		EncryptUtil encryptUtil=new EncryptUtil();
		log.info(new String(encryptUtil.encryptRequest(s.getBytes())));;
		log.info(encryptUtil.decrypt(null));
	}

}
