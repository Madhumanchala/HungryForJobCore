package com.comunus.hungryForJobCore.security.services;

import javax.servlet.http.HttpSession;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.BeanPropertyRowMapper;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Repository;

import com.comunus.hungryForJobCore.entity.CandidateUserMaster;
import com.comunus.hungryForJobCore.security.model.User;
import com.comunus.hungryForJobCore.util.EncryptUtil;

import lombok.extern.log4j.Log4j2;

@Log4j2
@Repository
public class UserDetailsServiceImpl implements UserDetailsService{
	
	@Autowired
	private JdbcTemplate jdbcTemplate;
	
	@Autowired
	private EncryptUtil encryptUtil;
	
	@Autowired
	HttpSession session;
	

	@Override
	public UserDetails loadUserByUsername(String username){
	log.info("@@@@@ loadUserByUsername @@@@@");	
	User user=null;
	try {
		String roleType=session.getAttribute("roletype")!=null?session.getAttribute("roletype").toString():null;
//		System.out.println("=== roleType ======== "+roleType);
		CandidateUserMaster candidateUserMaster=null;
		if(roleType.equals("candidate"))
		{
			candidateUserMaster = jdbcTemplate.queryForObject("select candidate_id,candidate_email,password from hfj_candidate_user_master where candidate_email=?",new BeanPropertyRowMapper<CandidateUserMaster>(CandidateUserMaster.class), username);
		}else if(roleType.equals("employer"))
		{
			candidateUserMaster=jdbcTemplate.queryForObject("select userid as candidate_id,companyEmailId as candidate_email,Password as password from hfj_candidate_company_master where companyEmailId=?",new BeanPropertyRowMapper<CandidateUserMaster>(CandidateUserMaster.class), username);
			session.setAttribute("querytype", "admin");
			if(candidateUserMaster==null)
			{
				session.setAttribute("querytype", "user");
				jdbcTemplate.queryForObject("select id as candidate_id,user_email as candidate_email,password as password from hfj_company_user_master where candidate_email=?",new BeanPropertyRowMapper<CandidateUserMaster>(CandidateUserMaster.class), username);
			}
			if(candidateUserMaster == null)
			{
				log.info(" ===== value is empty ======== ");
			}
			
		}
		log.info("@@candidateUserMaster :"+candidateUserMaster);
		if(true) {
			 user=new User();
			 user.setId(candidateUserMaster.getCandidateId());
			 user.setUsername(candidateUserMaster.getCandidateEmail());
			 user.setPassword(encryptUtil.decrypt(candidateUserMaster.getPassword()));
		}
	}catch(EmptyResultDataAccessException e) {
		log.error(e.getMessage());
		throw new UsernameNotFoundException("Invalid login");
	} 
	catch (Exception e) {
		e.printStackTrace();
		log.error(e.getMessage());
	}
	 return UserDetailsImpl.build(user);
    }
}
