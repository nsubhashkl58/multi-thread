package com.amro.util;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class ServiceThreadManager {
	Logger logger = LogManager.getLogger(ServiceThreadManager.class);

	private int threadPoolSize;

	private ExecutorService mobThreadPoolService;

	public ServiceThreadManager(int threadPoolSize) {
		this.logger.debug("constructor: entered with " + threadPoolSize);
		this.mobThreadPoolService = Executors.newFixedThreadPool(threadPoolSize);
	}

	public void executeRunnable(Runnable r1, CountDownLatch... cdl) {
		this.mobThreadPoolService.submit(r1);
	}

	public void shutDown() {
		this.logger.debug("shutDown: invoked");
		try {
			if (this.mobThreadPoolService != null)
				this.mobThreadPoolService.shutdown();
			this.logger.debug("Is executorShutdown : " + this.mobThreadPoolService.isShutdown());
		} catch (Exception ex) {
			this.logger.error("shutDown: Exception while shutting down " + ex.getMessage());
		}
		this.logger.debug("end shutDown: ");
	}

	public boolean isTerminated() {
		try {
			if (this.mobThreadPoolService != null)
				return this.mobThreadPoolService.isTerminated();
		} catch (Exception ex) {
			this.logger.error("isTerminated : Exception while shutting down");
		}
		return false;
	}

	public boolean isShutDown() {
		try {
			if (this.mobThreadPoolService != null)
				return this.mobThreadPoolService.isShutdown();
		} catch (Exception ex) {
			this.logger.error("isTerminated : Exception while invoking isShutDown");
		}
		return false;
	}

	public void await() {
		long tId = Thread.currentThread().getId();
		this.logger.debug(tId + " await : started");
		try {
			if (this.mobThreadPoolService != null) {
				if (!this.mobThreadPoolService.awaitTermination(120000L, TimeUnit.MILLISECONDS))
					this.mobThreadPoolService.shutdownNow();
				this.logger.debug(tId + " await : complete");
			}
		} catch (Exception ex) {
			this.logger.error("await : Exception while invoking await " + ex.getMessage());
			this.mobThreadPoolService.shutdownNow();
		}
	}
}
