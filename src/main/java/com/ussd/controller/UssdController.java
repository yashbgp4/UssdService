package com.ussd.controller;

import com.ussd.service.UssdService;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class UssdController {
	@Autowired
	UssdService service;

	@PostMapping(value = "/ussd", produces = MediaType.TEXT_PLAIN_VALUE)
	public String ussdCallback(HttpServletRequest request) {
		String sessionId = request.getParameter("sessionId");
		String serviceCode = request.getParameter("serviceCode");
		String phoneNumber = request.getParameter("phoneNumber");
		String text = request.getParameter("text");
		return service.getUssdMessage(sessionId, serviceCode, phoneNumber, text);
	}
}
