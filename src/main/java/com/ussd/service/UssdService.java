package com.ussd.service;

import org.springframework.stereotype.Service;

@Service
public interface UssdService {

	String getUssdMessage(String sessionId, String serviceCode, String phoneNumber, String text);
}
