package com.nexusgate.controlplane.analytics;public record AnalyticsSummary(long totalRequests,long successfulRequests,long failedRequests,double averageLatencyMs){}
