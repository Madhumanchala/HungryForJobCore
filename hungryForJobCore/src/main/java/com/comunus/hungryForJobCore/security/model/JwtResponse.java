package com.comunus.hungryForJobCore.security.model;

public class JwtResponse {
	private String token;
	private String type = "Bearer";
	private long id;
	private String planStatus;
	private String rolestatus;
	private String newemployer;
	private String companyId;

	public JwtResponse(String token, long id, String planStatus, String rolestatus, String newemployer,
			String companyId) {
		super();
		this.token = token;
		this.id = id;
		this.planStatus = planStatus;
		this.rolestatus = rolestatus;
		this.newemployer = newemployer;
		this.companyId = companyId;
	}

	public String getPlanStatus() {
		return planStatus;
	}

	public void setPlanStatus(String planStatus) {
		this.planStatus = planStatus;
	}

	public String getToken() {
		return token;
	}

	public void setToken(String token) {
		this.token = token;
	}

	public String getType() {
		return type;
	}

	public void setType(String type) {
		this.type = type;
	}

	public long getId() {
		return id;
	}

	public void setId(long id) {
		this.id = id;
	}

	public String getRolestatus() {
		return rolestatus;
	}

	public void setRolestatus(String rolestatus) {
		this.rolestatus = rolestatus;
	}

	public String getNewemployer() {
		return newemployer;
	}

	public void setNewemployer(String newemployer) {
		this.newemployer = newemployer;
	}

	public String getCompanyId() {
		return companyId;
	}

	public void setCompanyId(String companyId) {
		this.companyId = companyId;
	}

	@Override
	public String toString() {
		return "JwtResponse [token=" + token + ", type=" + type + ", id=" + id + ", planStatus=" + planStatus
				+ ", rolestatus=" + rolestatus + ", newemployer=" + newemployer + ", companyId=" + companyId + "]";
	}

}
