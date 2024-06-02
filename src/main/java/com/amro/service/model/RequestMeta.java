package com.amro.service.model;

import java.io.Serializable;
import java.util.Map;

import com.google.gson.annotations.SerializedName;

public class RequestMeta implements Serializable {
	@SerializedName("request-id")
	private String requestId;

	private Map<String, Object> params;

	public String getRequestId() {
		return this.requestId;
	}

	public void setRequestId(String requestId) {
		this.requestId = requestId;
	}

	public Map<String, Object> getParams() {
		return this.params;
	}

	public void setParams(Map<String, Object> params) {
		this.params = params;
	}
}
