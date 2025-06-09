package com.comunus.hungryForJobCore.util;

import java.util.List;

import javax.activation.DataSource;
import javax.mail.Message;
import javax.mail.internet.InternetAddress;
import javax.mail.internet.MimeMessage;
import javax.mail.util.ByteArrayDataSource;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.JavaMailSenderImpl;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Component;

import com.comunus.hungryForJobCore.config.Configs;

import lombok.extern.log4j.Log4j2;


@Component
@Log4j2
public class EmailUtil {


	@Autowired
	private JavaMailSender mailSender;
	
	@Autowired
	private JavaMailSenderImpl mailSenderImpl;
//	@Autowired
//	private Configs config;
	
	public String mailSend(String toMail, String mailSubject, String mailBody) {
		String status="1111";
		try {
//				JavaMailSenderImpl mailSenderImpl = config.mailProperitiesSet();
				MimeMessage message = mailSender.createMimeMessage();
				MimeMessageHelper helper;
				helper = new MimeMessageHelper(message, true);
				helper.setFrom(mailSenderImpl.getUsername());
				message.setRecipients(Message.RecipientType.TO, InternetAddress.parse(toMail));
				message.setSubject(mailSubject);
				message.setText(mailBody);
				try {
					mailSender.send(message);
					status="0000";
				} catch (Exception e) {
					e.printStackTrace();
					status="1111";
				}
		} catch (Exception mex) {
			mex.printStackTrace();
			log.info("Exception in occured === "+mex.getMessage());
			status="1111";
		}
		return status;
	}
	
	public String mailsendJobApplied(String toMail, String mailSubject, String mailBody) {
		String status="1111";
		try {
//				JavaMailSenderImpl mailSenderImpl = config.mailProperitiesSet();
				MimeMessage message = mailSender.createMimeMessage();
				MimeMessageHelper helper;
				helper = new MimeMessageHelper(message, true);
				helper.setFrom(mailSenderImpl.getUsername());
				message.setRecipients(Message.RecipientType.TO, InternetAddress.parse(toMail));
				message.setSubject(mailSubject);
				message.setText(mailBody);
				try {
					mailSender.send(message);
					status="0000";
				} catch (Exception e) {
					e.printStackTrace();
					status="1111";
				}
		} catch (Exception mex) {
			mex.printStackTrace();
			log.info("Exception is Occured ==== "+mex.getMessage());
			status="1111";
		}
		return status;
	}
	
	public String mailSendHtml(String toMail, String mailSubject, String mailBody) {
		String status="1111";
		try {
			MimeMessage message = mailSender.createMimeMessage();
	        MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");
	        
	        helper.setFrom(mailSenderImpl.getUsername());
	        helper.setTo(toMail);
	        helper.setSubject(mailSubject);
	        helper.setText(mailBody, true); 
				try {
					mailSender.send(message);
					status="0000";
				} catch (Exception e) {
					e.printStackTrace();
					status="1111";
				}
		} catch (Exception mex) {
			mex.printStackTrace();
			log.info("Exception in occured === "+mex.getMessage());
			status="1111";
		}
		return status;
	}
	
	public String mailSendHtmlAttachment(String toMail, String mailSubject, String mailBody,byte[] pdfResume,String filename,String filetype, List<String> interviewerEmail) {
		String status="1111";
		try {
			
			MimeMessage message = mailSender.createMimeMessage();
	        MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");
	        
	        helper.setFrom(mailSenderImpl.getUsername());
	        helper.setTo(toMail);
	        helper.setSubject(mailSubject);
	        helper.setText(mailBody, true);
	        for (String string : interviewerEmail) {
	        	helper.addCc(string);
			}
	       DataSource dataSource = new ByteArrayDataSource(pdfResume, filetype);
	       helper.addAttachment(filename, dataSource);
	       
				try {
					mailSender.send(message);
					status="0000";
				} catch (Exception e) {
					e.printStackTrace();
					status="1111";
				}
		} catch (Exception mex) {
			mex.printStackTrace();
			log.info("Exception in occured === "+mex.getMessage());
			status="1111";
		}
		return status;
	}
	

}
