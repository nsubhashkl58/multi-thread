package com.amro.service.model;

import java.util.Map;

import com.google.gson.annotations.SerializedName;

public class APIResponse {
	@SerializedName("request-meta")
	private RequestMeta reqMeta;

	@SerializedName("response-meta")
	private ResponseMeta resMeta;

	private Map<String, Object> data;

	public RequestMeta getReqMeta() {
		return this.reqMeta;
	}

	public void setReqMeta(RequestMeta reqMeta) {
		this.reqMeta = reqMeta;
	}

	public ResponseMeta getResMeta() {
		return this.resMeta;
	}

	public void setResMeta(ResponseMeta resMeta) {
		this.resMeta = resMeta;
	}

	public Map<String, Object> getData() {
		return data;
	}

	public void setData(Map<String, Object> data) {
		this.data = data;
	}

}
