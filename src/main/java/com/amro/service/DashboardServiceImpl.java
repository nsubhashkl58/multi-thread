package com.amro.service;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StopWatch;

import com.amro.service.model.APIResponse;
import com.amro.util.RestHelperService;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

@Service("dashboardService")
public class DashboardServiceImpl implements DashboardService {
	private static Logger logger = LogManager.getLogger(DashboardServiceImpl.class);

	@Autowired
	private RestHelperService restHelper;

	public String getSummaryForCustomer(String id) throws Exception {

		StopWatch serviceWatch = new StopWatch();
		serviceWatch.start();

		ConcurrentHashMap<String, Object> actionToResultsMap = new ConcurrentHashMap<>();

		ExecutorService threadPoolService = Executors.newVirtualThreadPerTaskExecutor();

		Runnable currentAccountDetailsRunnable = restHelper.getCurrentAccountDetails(id, actionToResultsMap);
		threadPoolService.submit(currentAccountDetailsRunnable);

		Runnable creditCardDetailsRunnable = restHelper.getCreditCardDetails(id, actionToResultsMap);
		threadPoolService.submit(creditCardDetailsRunnable);

		Runnable loanDetailsRunnable = restHelper.getLoanCount(id, actionToResultsMap);
		threadPoolService.submit(loanDetailsRunnable);

		Runnable depositDetailsRunnable = restHelper.getDepositDetails(id, actionToResultsMap);
		threadPoolService.submit(depositDetailsRunnable);

		threadPoolService.shutdown();
		threadPoolService.awaitTermination(2000, TimeUnit.MILLISECONDS);

		serviceWatch.stop();

		System.out.println("End getDashboard " + serviceWatch.getTotalTimeMillis() + " msec");

		System.out.println(actionToResultsMap);

		return createDashboardResponse(id, actionToResultsMap, serviceWatch.getTotalTimeMillis());
	}

	public String getSummaryForCustomerSequentially(String id) throws Exception {

		StopWatch serviceWatch = new StopWatch();
		serviceWatch.start();

		ConcurrentHashMap<String, Object> actionToResultsMap = new ConcurrentHashMap<>();
		restHelper.getCurrentAccountDetailsSeq(id, actionToResultsMap);
		restHelper.getCreditCardDetailsSeq(id, actionToResultsMap);
		restHelper.getLoanCountSeq(id, actionToResultsMap);
		restHelper.getDepositDetailsSeq(id, actionToResultsMap);

		serviceWatch.stop();

		System.out.println("End getDashboard " + serviceWatch.getTotalTimeMillis() + " msec");

		System.out.println(actionToResultsMap);

		return createDashboardResponse(id, actionToResultsMap, serviceWatch.getTotalTimeMillis());

	}

	private String createDashboardResponse(String customerId, Map<String, Object> data, long responseTime) {
		APIResponse ret = new APIResponse();
		Map<String, Object> requestParamsMap = new HashMap<>();
		requestParamsMap.put("customer-id", customerId);
		ret.setReqMeta(RestHelperService.constructRequestMeta(requestParamsMap));
		ret.setResMeta(RestHelperService.constructResponseMetaSuccess());
		ret.getResMeta().setTime(responseTime);
		ret.setData(data);
		Gson gson = (new GsonBuilder()).serializeNulls().create();
		return gson.toJson(ret);
	}
}
