package com.comunus.hungryForJobCore.model;

import lombok.Data;

@Data
public class ScheduledModel {

	private String id;
	private String status;
	private String validity;
	private String companyId;
	private String startDate;
	private String planId;
}
