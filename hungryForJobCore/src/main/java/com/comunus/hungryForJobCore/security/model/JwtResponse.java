package com.comunus.hungryForJobCore.security.model;



public class JwtResponse {
	  private String token;
	  private String type = "Bearer";
	  private long id;
	  private String planStatus;
	  private String rolestatus;
	  
	  
	public JwtResponse(String token, long id, String planStatus,String rolestatus) {
		super();
		this.token = token;
		this.id = id;
		this.planStatus = planStatus;
		this.rolestatus=rolestatus;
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


	@Override
	public String toString() {
		return "JwtResponse [token=" + token + ", type=" + type + ", id=" + id + ", planStatus=" + planStatus
				+ ", rolestatus=" + rolestatus + "]";
	}


	
	  
	  
    
    
}
