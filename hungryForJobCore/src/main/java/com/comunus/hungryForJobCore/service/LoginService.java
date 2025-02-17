package com.comunus.hungryForJobCore.service;

import com.comunus.hungryForJobCore.model.ForgotPasswordResponse;
import com.comunus.hungryForJobCore.model.ServiceResponseWrapperModel;
import com.comunus.hungryForJobCore.model.SignUp;
import com.comunus.hungryForJobCore.security.model.LoginRequest;

public  interface LoginService {
	public ServiceResponseWrapperModel<ForgotPasswordResponse> verifyEmailOnForgotPassword(String email) throws Exception;
	public ServiceResponseWrapperModel<ForgotPasswordResponse> verifyOTPOnForgotPassword(SignUp signUp);
	public ServiceResponseWrapperModel<ForgotPasswordResponse> forgotPassChangePassword(LoginRequest loginRequest) throws Exception;

}
