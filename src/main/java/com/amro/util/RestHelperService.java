package com.amro.util;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.lang.reflect.Type;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

import org.apache.http.client.config.RequestConfig;
import org.apache.http.client.methods.CloseableHttpResponse;
import org.apache.http.client.methods.HttpGet;
import org.apache.http.client.methods.HttpUriRequest;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.HttpClients;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.stereotype.Service;

import com.amro.service.model.APIResponse;
import com.amro.service.model.RequestMeta;
import com.amro.service.model.ResponseMeta;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

@Service("restHelper")
public class RestHelperService {

	String requestURL = "http://ergast.com/api/f1/2004/1/results.json";

	private static Logger logger = LogManager.getLogger(RestHelperService.class);

	public Runnable getCurrentAccountDetails(String id, ConcurrentHashMap<String, Object> actionToResultsMap) {
		return new Runnable() {
			@Override
			public void run() {
				// Dummy call to simulate upstream API request
				getDataResponse(requestURL);
				populateMapWithCurrentAccountDetails(actionToResultsMap);
			}
		};
	}

	public void getCurrentAccountDetailsSeq(String id, ConcurrentHashMap<String, Object> actionToResultsMap) {
		// Dummy call to simulate upstream API request
		getDataResponse(requestURL);
		populateMapWithCurrentAccountDetails(actionToResultsMap);

	}

	public void populateMapWithCurrentAccountDetails(ConcurrentHashMap<String, Object> actionToResultsMap) {
		HashMap<String, Object> currentAccount = new HashMap<String, Object>();
		currentAccount.put("name", "S NOTTUNTAVITA");
		currentAccount.put("number", "NL52 ABNA 0346 0678 71");
		currentAccount.put("balance", 2201);

		actionToResultsMap.put("current-account-details", currentAccount);
	}

	public Runnable getCreditCardDetails(String id, ConcurrentHashMap<String, Object> actionToResultsMap) {
		return new Runnable() {
			@Override
			public void run() {
				// Dummy call to simulate upstream API request
				getDataResponse(requestURL);
				populateMapWithCreditCardDetails(actionToResultsMap);
			}
		};
	}

	public void getCreditCardDetailsSeq(String id, ConcurrentHashMap<String, Object> actionToResultsMap) {
		// Dummy call to simulate upstream API request
		getDataResponse(requestURL);
		populateMapWithCreditCardDetails(actionToResultsMap);
	}

	public void populateMapWithCreditCardDetails(ConcurrentHashMap<String, Object> actionToResultsMap) {
		HashMap<String, Object> creditCardAccount = new HashMap<String, Object>();
		creditCardAccount.put("name", "S NOTTUNTAVITA");
		creditCardAccount.put("number", "5100 1234 5678 1300");
		creditCardAccount.put("balance", 120);

		actionToResultsMap.put("credit-card-details", creditCardAccount);
	}

	public Runnable getLoanCount(String id, ConcurrentHashMap<String, Object> actionToResultsMap) {
		return new Runnable() {
			@Override
			public void run() {
				// Dummy call to simulate upstream API request
				getDataResponse(requestURL);
				populateMapWithLoanCount(actionToResultsMap);
			}
		};
	}

	public void getLoanCountSeq(String id, ConcurrentHashMap<String, Object> actionToResultsMap) {
		// Dummy call to simulate upstream API request
		getDataResponse(requestURL);
		populateMapWithLoanCount(actionToResultsMap);

	}

	public void populateMapWithLoanCount(ConcurrentHashMap<String, Object> actionToResultsMap) {
		HashMap<String, Object> loanCount = new HashMap<String, Object>();
		loanCount.put("count", 2);

		actionToResultsMap.put("loan-details", loanCount);
	}

	public Runnable getDepositDetails(String id, ConcurrentHashMap<String, Object> actionToResultsMap) {
		return new Runnable() {
			@Override
			public void run() {
				// Dummy call to simulate upstream API request
				getDataResponse(requestURL);
				populateMapWithDepositAmount(actionToResultsMap);
			}
		};
	}

	public void getDepositDetailsSeq(String id, ConcurrentHashMap<String, Object> actionToResultsMap) {

		// Dummy call to simulate upstream API request
		getDataResponse(requestURL);
		populateMapWithDepositAmount(actionToResultsMap);

	}

	public void populateMapWithDepositAmount(ConcurrentHashMap<String, Object> actionToResultsMap) {
		HashMap<String, Object> depositAmount = new HashMap<String, Object>();
		depositAmount.put("balance", 530);

		actionToResultsMap.put("deposit-details", depositAmount);
	}

	public static Map<String, Object> getDataResponse(String requestURL) {
		HttpGet method = null;
		Map<String, Object> ret = null;
		long tId = Thread.currentThread().getId();
		try {
			RequestConfig config = RequestConfig.custom().setConnectTimeout(1000).build();
			CloseableHttpClient client = HttpClients.custom().setDefaultRequestConfig(config).build();
			method = new HttpGet(requestURL);
			method.setConfig(config);

			long startTime = getTime();
			CloseableHttpResponse response = client.execute((HttpUriRequest) method);
			logger.info("TID::" + tId + "::REST URL IS :::::::" + method.getURI().toString() + "::SC::"
					+ response.getStatusLine().getStatusCode() + "::TIME::" + getTimeDiff(startTime));
			if (response.getStatusLine().getStatusCode() == 200) {
				BufferedReader reader = null;
				InputStream is = null;
				try {
					Gson gson = new Gson();
					is = response.getEntity().getContent();
					reader = new BufferedReader(new InputStreamReader(is, StandardCharsets.UTF_8));
					Type genericResultsMapType = (new TypeToken<Map<String, Object>>() {

					}).getType();
					ret = (Map<String, Object>) gson.fromJson(reader, genericResultsMapType);
				} catch (Exception ex) {
					ex.printStackTrace();
				}
			} else {
				logger.error("NOT ABLE TO CONNECT TO REQUEST URL :::::::" + method.getURI().toString());
				ret = new HashMap<>();
				ret.put("errorCode", "ERR_002");
			}
		} catch (Exception e) {
			logger.error("Received Exception while invoking REQUEST URL :::::::" + requestURL);
			e.printStackTrace();
			ret = new HashMap<>();
			ret.put("errorCode", "ERR_001");
		} finally {
			method.releaseConnection();
		}
		return ret;
	}

	private static long getTime() {
		return System.currentTimeMillis();
	}

	private static long getTimeDiff(long startTime) {
		return System.currentTimeMillis() - startTime;
	}

	public static APIResponse constructGenericFailureResponse(Map<String, Object> requestParamsMap, String errCode) {
		APIResponse ret = new APIResponse();
		ret.setReqMeta(constructRequestMeta(requestParamsMap));
		ret.setResMeta(constructResponseMetaFailure(errCode));
		ret.setData(null);
		return ret;
	}

	public static RequestMeta constructRequestMeta(Map<String, Object> paramsMap) {
		RequestMeta reqMeta = new RequestMeta();
		reqMeta.setRequestId(UUID.randomUUID().toString());
		if (paramsMap != null)
			reqMeta.setParams(paramsMap);
		return reqMeta;
	}

	public static ResponseMeta constructResponseMetaSuccess() {
		ResponseMeta resMeta = new ResponseMeta();
		resMeta.setStatusCode(200);
		resMeta.setSuccess(true);
		resMeta.setError(false);
		resMeta.setMsg("Success");
		return resMeta;
	}

	public static ResponseMeta constructResponseMetaFailure(String errorCode) {
		ResponseMeta resMeta = new ResponseMeta();
		resMeta.setStatusCode(200);
		resMeta.setSuccess(false);
		resMeta.setError(true);
		resMeta.setMsg((String) errorCode);
		return resMeta;
	}
}
