package com.store.response;

import java.util.Map;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

@AllArgsConstructor
@Getter @Setter
public class APIResponse<T> {

	private boolean success;
	private int statusCode;
	private String message;
	private String dateTime;
	private T data;
	private Map<String, String> error;
}
