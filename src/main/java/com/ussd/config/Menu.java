package com.ussd.config;

import java.util.Map;

public class Menu {
	public String getText() {
		return text;
	}

	public void setText(String text) {
		this.text = text;
	}

	public String getGoBack() {
		return goBack;
	}

	public void setGoBack(String goBack) {
		this.goBack = goBack;
	}

	public String getExit() {
		return exit;
	}

	public void setExit(String exit) {
		this.exit = exit;
	}

	public Map<String, String> getOptions() {
		return options;
	}

	public void setOptions(Map<String, String> options) {
		this.options = options;
	}

	public String text;
	public String goBack;
	public String exit;
	public Map<String, String> options;
}
