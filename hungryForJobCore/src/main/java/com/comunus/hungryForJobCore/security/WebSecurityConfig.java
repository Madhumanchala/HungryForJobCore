package com.comunus.hungryForJobCore.security;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import com.comunus.hungryForJobCore.security.jwt.AuthEntryPointJwt;
import com.comunus.hungryForJobCore.security.jwt.AuthTokenFilter;
import com.comunus.hungryForJobCore.security.services.UserDetailsServiceImpl;

/*import com.comunus.hungryForJobsCore.security.jwt.AuthEntryPointJwt;
import com.comunus.hungryForJobsCore.security.jwt.AuthTokenFilter;
import com.comunus.hungryForJobsCore.security.services.UserDetailsServiceImpl;*/

@Configuration
@EnableWebSecurity
public class WebSecurityConfig {

	@Autowired
	UserDetailsServiceImpl userDetailsService;

	@Autowired
	private AuthEntryPointJwt unauthorizedHandler;

	@Bean
	public AuthTokenFilter authenticationJwtTokenFilter() {
		return new AuthTokenFilter();
	}

	@Bean
	public DaoAuthenticationProvider authenticationProvider() {
		DaoAuthenticationProvider authProvider = new DaoAuthenticationProvider();

		authProvider.setUserDetailsService(userDetailsService);
		authProvider.setPasswordEncoder(passwordEncoder());
		

		return authProvider;
	}

	@Bean
	public AuthenticationManager authenticationManager(AuthenticationConfiguration authConfig) throws Exception {
		return authConfig.getAuthenticationManager();
	}

	@Bean
	public PasswordEncoder passwordEncoder() {
		return new BCryptPasswordEncoder();
	}

	@Bean
	public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
		http.csrf(csrf -> csrf.disable())
				.exceptionHandling(exception -> exception.authenticationEntryPoint(unauthorizedHandler))
				.sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
				.authorizeHttpRequests(auth -> auth.antMatchers("/login").permitAll()
						.antMatchers("/login/forgotPassVerifyEmail").permitAll()
						.antMatchers("/login/forgotPassVerifyOtp").permitAll()
						.antMatchers("/login/forgotPassChangePassword").permitAll()
						.antMatchers("/ExistedEmail").permitAll()
						.antMatchers("/ValidateOtp").permitAll()
						.antMatchers("/candiateRegister").permitAll()
						.antMatchers("/registerExperience").permitAll()
						.antMatchers("/candiateExperienceRegistered").permitAll()
						.antMatchers("/saveEmployeementDetails").permitAll()
						.antMatchers("/education").permitAll()
						.antMatchers("/getCourseDetails").permitAll()
						.antMatchers("/saveEducationDetails").permitAll()
						.antMatchers("/saveLastStep").permitAll()
						.antMatchers("/getEmploymentDetails").permitAll()
						.antMatchers("/lastStep").permitAll()
						.antMatchers("/saveEmployer").permitAll()
						.antMatchers("/EmployerValidateOtp").permitAll()
						.antMatchers("/SaveCompanydetails").permitAll()
						.antMatchers("/getAllIndustries").permitAll()
						.antMatchers("/industrylist").permitAll()
						.antMatchers("/saveIndustryDetails").permitAll()
						.antMatchers("/saveEducationDetails").permitAll()
						.antMatchers("/saveLastStep").permitAll()
						.antMatchers("/getEmploymentDetails").permitAll()
						.antMatchers("/lastStep").permitAll()
						.antMatchers("/saveEmployer").permitAll()
						.antMatchers("/EmployerValidateOtp").permitAll()
						.antMatchers("/SaveCompanydetails").permitAll()
						.antMatchers("/getAllIndustries").permitAll()
						.antMatchers("/index").permitAll()
						.antMatchers("/fetchSkillFramework").permitAll()
						.antMatchers("/fetchCompanyDetails").permitAll()
						.antMatchers("/addNewCompany").permitAll()
						.antMatchers("/loginCheck").permitAll()
						.antMatchers("/empaddCandidates").permitAll()
						.antMatchers("/searchedJob").permitAll()
						.antMatchers("/expireOtp").permitAll()
						.antMatchers("/resendotpcandidate").permitAll()
						
//						.antMatchers("/admindashboard").permitAll()
//						.antMatchers("/updatePlanStatus").permitAll()
//						.antMatchers("/adminpricingplandetails").permitAll()
//						.antMatchers("/registerPlanDetails").permitAll()
//						.antMatchers("/updateplanpriority").permitAll()
//						.antMatchers("/updateplandetails").permitAll()
						.antMatchers("/adminchangepassword").permitAll()
						.anyRequest().authenticated());

		http.authenticationProvider(authenticationProvider());

		http.addFilterBefore(authenticationJwtTokenFilter(), UsernamePasswordAuthenticationFilter.class);

		return http.build();
	}
}
