package com.ussd.serviceImpl;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.ussd.config.Menu;
import com.ussd.service.UssdService;
import jakarta.annotation.PostConstruct;
import org.springframework.stereotype.Service;

import java.io.FileNotFoundException;
import java.io.InputStream;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.HashMap;
import java.util.Map;

@Service
public class UssdServiceImpl implements UssdService {

    private Map<String, Menu> menus;
    private final Map<String, Deque<String>> sessionHistory = new HashMap<>();

    @PostConstruct
    public void init() throws Exception {
        ObjectMapper mapper = new ObjectMapper();

        // Load menu.json from classpath
        try (InputStream inputStream = getClass().getClassLoader().getResourceAsStream("menu.json")) {
            if (inputStream == null) {
                throw new FileNotFoundException("menu.json not found in resources!");
            }
            menus = mapper.readValue(inputStream, new TypeReference<Map<String, Menu>>() {});
        }
    }

    @Override
    public String getUssdMessage(String sessionId, String serviceCode, String phoneNumber, String text) {
        String[] inputs = text.isEmpty() ? new String[]{} : text.split("\\*");
        sessionHistory.putIfAbsent(sessionId, new ArrayDeque<>());
        Deque<String> history = sessionHistory.get(sessionId);

        if (history.isEmpty()) {
            history.push("MAIN"); // Start at main menu
            return menus.get("MAIN").getText();
        }

        String currentMenuKey = history.peek();
        Menu currentMenu = menus.get(currentMenuKey);
        String userChoice = inputs[inputs.length - 1];
        String nextKey = currentMenu.getOptions().get(userChoice);

        if (nextKey == null) {
            return "END Invalid option. Please try again.";
        }

        switch (nextKey.toUpperCase()) {
            case "EXIT":
                sessionHistory.remove(sessionId);
                return "END Thank you for banking with us.";

            case "GOBACK":
                if (history.size() > 1) {
                    history.pop();
                    return menus.get(history.peek()).getText();
                } else {
                    return menus.get("MAIN").getText();
                }

            case "ACCOUNT_BALANCE":
                return handleAccountBalance(history.peek());

            default:
                history.push(nextKey);
                return menus.get(nextKey).getText();
        }
    }

    private String handleAccountBalance(String parentMenuKey) {
        String accountNumber = "";
        double balance = 0;
        String type = "";
        String balOrOut = "";

        switch (parentMenuKey) {
            case "LOANS":
                type = "loan";
                balOrOut = "outstanding amount";
                accountNumber = "101CLPL******244";
                balance = 17825.98;
                break;
            case "SAVINGS":
                type = "savings";
                balOrOut = "balance";
                accountNumber = "1010011*****711";
                balance = 17825.98;
                break;
            case "DEPOSIT":
                type = "deposit";
                balOrOut = "balance";
                accountNumber = "1010011*****717";
                balance = 22573.98;
                break;
        }

        String template = menus.get("ACCOUNT_BALANCE").getText();
        return template.replace("{type}", type)
                       .replace("{acc}", accountNumber)
                       .replace("{balalceOrOutstanding}", balOrOut)
                       .replace("{bal}", String.valueOf(balance))
                       + "\n\nThank you for banking with us.";
    }
}
