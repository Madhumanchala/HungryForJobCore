package com.comunus.hungryForJobCore.entity;

import java.util.Date;

import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class CandidateUserMaster {

	private long candidateId;
	private String candidateEmail;
	private long candidateMobile;
	private String password;
	private Date lastLogin;
	private Date lastUpdatedDate;
	private Date createdDate;
	private Date modifiedDate;
	private String companyId;

}
