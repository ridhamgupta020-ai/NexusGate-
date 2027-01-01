package com.nexusgate.controlplane.health;public record ServiceHealth(String service,String status,int httpStatus,String checkedAt,String detail){}
