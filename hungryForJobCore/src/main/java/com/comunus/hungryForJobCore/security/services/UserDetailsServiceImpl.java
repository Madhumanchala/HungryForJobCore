package com.comunus.hungryForJobCore.security.services;

import java.util.Optional;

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
public class UserDetailsServiceImpl implements UserDetailsService {

	@Autowired
	private JdbcTemplate jdbcTemplate;

	@Autowired
	private EncryptUtil encryptUtil;

	@Autowired
	HttpSession session;

	@Override
	public UserDetails loadUserByUsername(String username) {
		log.info("@@@@@ loadUserByUsername @@@@@");
		User user = null;
		String role = null;
		try {
			String roleType = session.getAttribute("roletype") != null ? session.getAttribute("roletype").toString()
					: null;
//		System.out.println("=== roleType ======== "+roleType);
			Optional<CandidateUserMaster> candidateUserMaster = null;
			Optional<CandidateUserMaster> candidateAdminrMaster = null;
			if (roleType.equals("candidate")) {
				candidateUserMaster = getCandidateUser(username);
				role = "candidate";
			} else if (roleType.equals("employer")) {
				candidateUserMaster = getEmployerUser(username);
				session.setAttribute("querytype", "user");
				if (candidateUserMaster.isPresent()) {
					log.info("it is a user");
					candidateAdminrMaster = getEmployerAdmin(username);
					if (candidateAdminrMaster.isPresent()) {
						session.setAttribute("querytype", "employeradmin");
						role = "employeradmin";
					} else {
						session.setAttribute("querytype", "user");
						role = "user";
					}

				} else {
					candidateAdminrMaster = getEmployerAdmin(username);
					if (candidateAdminrMaster.isPresent()) {
						session.setAttribute("querytype", "admin");
						role = "admin";
					} else {
						log.info("user is not Present in it ");
					}

				}

			} else if (roleType.equals("operations")) {
				session.setAttribute("querytype", "operations");
				candidateUserMaster = getAdminOperations(username);
				role = "operations";
			}
			log.info("@@candidateUserMaster :" + candidateUserMaster);
			if (true) {
				user = new User();
				if (role.equals("admin")) {
					user.setId(candidateAdminrMaster.get().getCandidateId());
					user.setUsername(candidateAdminrMaster.get().getCandidateEmail());
					user.setPassword(encryptUtil.decrypt(candidateAdminrMaster.get().getPassword()));

				} else if (role.equals("employeradmin")) {
					user.setId(candidateUserMaster.get().getCandidateId());
					user.setUsername(candidateUserMaster.get().getCandidateEmail());
					user.setPassword(encryptUtil.decrypt(candidateUserMaster.get().getPassword()));
				} else if (role.equals("operations")) {
					user.setId(candidateUserMaster.get().getCandidateId());
					user.setUsername(candidateUserMaster.get().getCandidateEmail());
					user.setPassword(encryptUtil.decrypt(candidateUserMaster.get().getPassword()));
				} else if (role.equals("user")) {
					user.setId(candidateUserMaster.get().getCandidateId());
					user.setUsername(candidateUserMaster.get().getCandidateEmail());
					user.setPassword(encryptUtil.decrypt(candidateUserMaster.get().getPassword()));
					user.setCompanyId(candidateUserMaster.get().getCompanyId());
				} else {
					user.setId(candidateUserMaster.get().getCandidateId());
					user.setUsername(candidateUserMaster.get().getCandidateEmail());
					user.setPassword(encryptUtil.decrypt(candidateUserMaster.get().getPassword()));
				}

			}
		} catch (EmptyResultDataAccessException e) {
			log.error(e.getMessage());
			throw new UsernameNotFoundException("Invalid login");
		} catch (Exception e) {
			e.printStackTrace();
			log.error(e.getMessage());
		}
		return UserDetailsImpl.build(user);
	}

	private Optional<CandidateUserMaster> getCandidateUser(String username) {
		try {
			return Optional.ofNullable(jdbcTemplate.queryForObject(
					"SELECT candidate_id, candidate_email, password FROM hfj_candidate_user_master WHERE candidate_email=?",
					new BeanPropertyRowMapper<>(CandidateUserMaster.class), username));
		} catch (EmptyResultDataAccessException e) {
			log.warn("No candidate user found for email: {}", username);
			return Optional.empty();
		}
	}

	private Optional<CandidateUserMaster> getEmployerUser(String username) {
		try {
			return Optional.ofNullable(jdbcTemplate.queryForObject(
					"SELECT id AS candidate_id, user_email AS candidate_email, password,company_id FROM hfj_company_user_master WHERE user_email=? AND status=1",
					new BeanPropertyRowMapper<>(CandidateUserMaster.class), username));
		} catch (EmptyResultDataAccessException e) {
			log.warn("No employer user found for email: {}", username);
			return Optional.empty();
		}
	}

	private Optional<CandidateUserMaster> getEmployerAdmin(String username) {
		try {
			return Optional.ofNullable(jdbcTemplate.queryForObject(
					"SELECT userid AS candidate_id, companyEmailId AS candidate_email, Password FROM hfj_candidate_company_master WHERE companyEmailId=?",
					new BeanPropertyRowMapper<>(CandidateUserMaster.class), username));
		} catch (EmptyResultDataAccessException e) {
			log.warn("No employer admin found for email: {}", username);
			return Optional.empty();
		}
	}

	private Optional<CandidateUserMaster> getAdminOperations(String username) {
		try {
			return Optional.ofNullable(jdbcTemplate.queryForObject(
					"SELECT id AS candidate_id, emailId AS candidate_email, password FROM hfj_admin_user_master WHERE emailId=?",
					new BeanPropertyRowMapper<>(CandidateUserMaster.class), username));
		} catch (EmptyResultDataAccessException e) {
			log.warn("No employer admin found for email: {}", username);
			return Optional.empty();
		}
	}

}
