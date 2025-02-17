package com.comunus.hungryForJobCore.config;


import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Properties;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.mail.javamail.JavaMailSenderImpl;

import lombok.extern.log4j.Log4j2;

@Configuration
@Log4j2
public class Configs {

	@Autowired
	JdbcTemplate jdbcTemplate;
	
	@Bean
	public JavaMailSenderImpl mailProperitiesSet() throws Exception {	
		JavaMailSenderImpl mailSender = new JavaMailSenderImpl();
		Properties prop = mailSender.getJavaMailProperties();
		try {
			List<Map<String, Object>> data= jdbcTemplate.queryForList("SELECT * FROM hfj_master_mail");	
			if(data!=null) {
				data.stream().forEach(ob->{
					mailSender.setUsername(Optional.ofNullable(ob.get("mailId")).map(Object::toString).orElse(null));
					mailSender.setPassword(Optional.ofNullable(ob.get("password")).map(Object::toString).orElse(null));
					mailSender.setHost(Optional.ofNullable(ob.get("host")).map(Object::toString).orElse(null));
					mailSender.setProtocol(Optional.ofNullable(ob.get("protocol")).map(Object::toString).orElse(null));
					mailSender.setPort(Optional.ofNullable(ob.get("port")).map(Object::toString).map(Integer::valueOf).orElse(null));
					
					prop.put("mail.smtp.auth", "true");
					prop.put("mail.smtp.socketFactory.port", "465");
					prop.put("mail.smtp.socketFactory.class", "javax.net.ssl.SSLSocketFactory");
					prop.put("mail.smtp.starttls.enable", "false"); 
				});
			}
		}catch(EmptyResultDataAccessException e) {
			log.error(e.getMessage());
			throw new Exception("No URLS mapped in master_url table.");
		} 
		catch (Exception e) {
			e.printStackTrace();
			log.error(e.getMessage());
		}
		return mailSender;
	}	
}
