package com.store.response;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Map;

public class APIResponseBuilder {
	
	public static <T> APIResponse<T> success(int statusCode, String message, T data){
		return new APIResponse<T>(true, statusCode, message, LocalDateTime.now().format(DateTimeFormatter.ofPattern("MMM d, yyyy 'at' h:mm a")), data, null);
	}
	
	public static <T> APIResponse<T> error(int statusCode, String message){
		return new APIResponse<T>(false, statusCode, message, LocalDateTime.now().format(DateTimeFormatter.ofPattern("MMM d, yyyy 'at' h:mm a")), null, null);
	}
	
	public static <T> APIResponse<T> validationError(int statusCode, String message, Map<String, String> error) {
		return new APIResponse<T>(false, statusCode, message, LocalDateTime.now().format(DateTimeFormatter.ofPattern("MMM d, yyyy 'at' h:mm a")), null, error);
	}

}
