package com.luxury.util;

import java.io.UnsupportedEncodingException;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Component;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import jakarta.servlet.http.HttpServletRequest;

@Component
public class CommonUtil {

	@Autowired
	private JavaMailSender mailSender;

	public Boolean sendMail(String url, String reciepentEmail) throws UnsupportedEncodingException, MessagingException {
		MimeMessage message = mailSender.createMimeMessage();
		MimeMessageHelper messageHelper = new MimeMessageHelper(message);
		messageHelper.setFrom("nikhilbadhe15@gmail.com", "Emerald Envy");
		messageHelper.setTo(reciepentEmail);
		String emailContent = "<p>Hello,</p>" + "<p>You have requested to reset your password.</p>"
				+ "<p>Click the link below to change your password:</p>" + "<p><a href=\"" + url
				+ "\">Change my password</a></p>";

		messageHelper.setSubject("Password Reset");
		messageHelper.setText(emailContent, true);
		mailSender.send(message);
		return true;
	}

	public static String generateUrl(HttpServletRequest httpServletRequest) {
		String siteUrl = httpServletRequest.getRequestURL().toString();
		return siteUrl.replace(httpServletRequest.getServletPath(), "");

	}
}
