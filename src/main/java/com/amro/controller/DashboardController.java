package com.amro.controller;

import java.util.HashMap;
import java.util.Map;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.StopWatch;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

import com.amro.service.DashboardService;
import com.amro.service.model.APIResponse;
import com.amro.util.RestHelperService;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

import io.swagger.annotations.ApiOperation;

@RestController
@RequestMapping("/v1/dashboard")
public class DashboardController {

	@Autowired
	DashboardService dashboardService;

	private static Logger logger = LoggerFactory.getLogger(DashboardController.class);

	@ApiOperation(value = "Allows to get all the dashboard data")
	@RequestMapping(value = { "/{executionType}/customer/{id}" }, method = { RequestMethod.GET }, produces = {
			"application/json; charset=utf-8" })
	@ResponseBody
	public String getDashboard(@PathVariable String executionType, @PathVariable String id, HttpServletRequest request,
			HttpServletResponse response) {

		logger.info("getDashboard: entered with custId = " + id);
		StopWatch controllerSW = new StopWatch();
		controllerSW.start();
		try {
			String retJson = "";

			if (executionType.equalsIgnoreCase("seq")) {
				retJson = dashboardService.getSummaryForCustomerSequentially(id);
			} else {
				retJson = dashboardService.getSummaryForCustomer(id);
			}

			controllerSW.stop();
			logger.info("End getDashboard " + controllerSW.getTotalTimeMillis() + " msec");
			return retJson;
		} catch (Exception e) {

			Map<String, Object> requestParamsMap = new HashMap<>();
			requestParamsMap.put("customer-id", id);
			APIResponse ret = RestHelperService.constructGenericFailureResponse(requestParamsMap, "ERR_002");
			Gson gson = (new GsonBuilder()).serializeNulls().create();
			controllerSW.stop();
			logger.error("Error getDashboard " + controllerSW.getTotalTimeMillis() + " msec");
			return gson.toJson(ret);

		}

	}

}
