package com.comunus.hungryForJobCore.service.employeerService;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.apache.commons.codec.binary.Base64;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.SqlParameterSource;
import org.springframework.jdbc.core.simple.SimpleJdbcCall;
import org.springframework.stereotype.Service;

import com.comunus.hungryForJobCore.employeer.Model.FolderDetails;
import com.comunus.hungryForJobCore.employeer.Model.SearchReq;
import com.comunus.hungryForJobCore.employeer.Model.SearchResp;
import com.comunus.hungryForJobCore.exception.CustomException;
import com.comunus.hungryForJobCore.model.APIErrorModel;
import com.comunus.hungryForJobCore.model.ResponseModel;
import com.comunus.hungryForJobCore.model.ServiceResponseWrapperModel;

import lombok.extern.log4j.Log4j2;

@Log4j2
@Service
public class FolderEmployerServiceImpl implements FolderEmployerService{

	@Autowired
	JdbcTemplate jdbctemplate;
	
	
	
	@Override
	public ServiceResponseWrapperModel<ResponseModel> folderCandidatesDetails(FolderDetails folderdetails) {
		// TODO Auto-generated method stub
		ServiceResponseWrapperModel<ResponseModel> response = new ServiceResponseWrapperModel<>();
		ResponseModel resp = new ResponseModel();
		List<FolderDetails> folderCandidatesDetails = new ArrayList<>();
		String type=null;
		try {
			
			if(folderdetails.getFilterDays() != null)
			{
				type="folderdetailsbetweendates";
			}else
			{
				type="folderCandidatesDetails";
			}
			SimpleJdbcCall simplejdbccall = new SimpleJdbcCall(jdbctemplate);
			SqlParameterSource in = new MapSqlParameterSource()
			.addValue("Json_data",new JSONObject(folderdetails)).addValue("flag", type);
			
			Map<String,Object> out = simplejdbccall.withProcedureName("HFJ_FOLDER_GET_DETAILS").execute(in);
			log.info(out);
			log.info("status === "+out.get("sp_status"));
			log.info("message === "+out.get("message"));
			if((Integer)out.get("sp_status") == 0)
			{
				List<Map<String,Object>> resultset = (List<Map<String, Object>>) out.get("#result-set-1");
				for(Map<String,Object> map:resultset)
				{
					FolderDetails folder = new FolderDetails();
					folder.setId(map.get("id")!=null?map.get("id").toString():null);
					folder.setFoldername(map.get("folder_name")!=null?map.get("folder_name").toString():null);
					String inputDate=map.get("created_date").toString();
					String dateOnly = inputDate.split("T")[0];

			        // Define the output format
			        DateTimeFormatter outputFormatter = DateTimeFormatter.ofPattern("dd MMM, yyyy");

			        // Parse and format the date
			        LocalDate date = LocalDate.parse(dateOnly);
			        String formattedDate = date.format(outputFormatter);

					folder.setCreatedDate(formattedDate);
					folder.setTotalCandidates(map.get("candidate_count")!=null?map.get("candidate_count").toString():null);
					folderCandidatesDetails.add(folder);
				}
				resp.setFolderDetails(folderCandidatesDetails);
				response.setErrors(new APIErrorModel("0000","fetched Suceesfully"));
			}else
			{
				log.info(out.get("sp_status"));
				log.info(out.get("message"));
				response.setErrors(new APIErrorModel("1111", "Please Try again later!!"));
				throw new CustomException("Please Try again later!!");
			}
			response.setData(resp);
		} catch (Exception e) {
			e.printStackTrace();
			response.setErrors(new APIErrorModel("1111", "Please Try again later!!"));
			log.info("fetchfolderDetails exception Error is Occured"+e.getMessage());
			// TODO: handle exception
		}
		return response;
	}



	@Override
	public ServiceResponseWrapperModel<ResponseModel> getCandidatesDeailsInFolder(FolderDetails folderdetails) {
		// TODO Auto-generated method stub
		ServiceResponseWrapperModel<ResponseModel> response = new ServiceResponseWrapperModel<>();
		ResponseModel resp = new ResponseModel();
		List<String> detailsOfCandidateId = new ArrayList<>();
		List<FolderDetails> folderDetailsCandidates = new ArrayList<>();
		try {
			 String sql = "select candidateId from hfj_employer_candidatefolderdetails where folderId=?";
	         List<Map<String, Object>> rows = jdbctemplate.queryForList(sql,folderdetails.getId());
	         for (Map<String, Object> map : rows) {
	        	 detailsOfCandidateId.add(map.get("candidateId")!=null?map.get("candidateId").toString():null);
	         }
	         folderdetails.setCandidateId(String.join(",", detailsOfCandidateId));
	         	SimpleJdbcCall simplejdbccall = new SimpleJdbcCall(jdbctemplate);
				SqlParameterSource in = new MapSqlParameterSource()
				.addValue("Json_data",new JSONObject(folderdetails)).addValue("flag", "candidateDetailsoffolder");
				
				Map<String,Object> out = simplejdbccall.withProcedureName("HFJ_FOLDER_GET_DETAILS").execute(in);
				log.info(out);
				log.info("status === "+out.get("sp_status"));
				log.info("message === "+out.get("message"));
				if((Integer)out.get("sp_status") == 0)
				{
					List<Map<String,Object>> resultset = (List<Map<String, Object>>) out.get("#result-set-1");
					for(Map<String,Object> map:resultset)
					{
						FolderDetails candidatesDetails = new FolderDetails();
						candidatesDetails.setId(map.get("candidate_id")!=null?map.get("candidate_id").toString():null);;
						candidatesDetails.setName(map.get("candidate_name")!=null?map.get("candidate_name").toString():null);
						candidatesDetails.setMobileNumber(map.get("alternate_mobile")!=null?map.get("alternate_mobile").toString():null);
						candidatesDetails.setCurrent_ctc(map.get("current_ctc")!=null?map.get("current_ctc").toString():null);
						candidatesDetails.setCityNames(map.get("city_names")!=null?map.get("city_names").toString():null);
						candidatesDetails.setCurrentLocation(map.get("current_location")!=null?map.get("current_location").toString():null);
						String years=null;
						String months=null;
						if(map.get("total_exp_years")!=null)
						{
							years=map.get("total_exp_years").toString();
						}else
						{
							years="0";
						}
						if(map.get("total_exp_months")!=null)
						{
							months=map.get("total_exp_months").toString();
						}else
						{
							months="0";
						}
						candidatesDetails.setTotalexperience(years+"."+months);
						candidatesDetails.setExpectedCtc(map.get("expected_ctc")!=null?formatSalary(Double.valueOf(map.get("expected_ctc").toString())):null);
						candidatesDetails.setCourseName(map.get("course_names")!=null?map.get("course_names").toString():null);
						candidatesDetails.setInstituteNames(map.get("inst_names")!=null?map.get("inst_names").toString():null);
						candidatesDetails.setCourseEndYear(map.get("course_end_years")!=null?map.get("course_end_years").toString():null);
						candidatesDetails.setSkillsNames(map.get("tech_names")!=null?map.get("tech_names").toString():null);
						byte[] profileImage = map.get("profile_image") != null ? (byte[]) map.get("profile_image")
								: new byte[0];
						String base64ProfileImage = new String(Base64.encodeBase64(profileImage), "UTF-8");
						candidatesDetails.setImage(base64ProfileImage);
						String SQL_VIEW_COUNT = "select count(candidateId) from hfj_job_planDeductionHistory where type='phoneNumber' and candidateId=?";
						@SuppressWarnings("deprecation")
						Integer viewsCount = jdbctemplate.queryForObject(SQL_VIEW_COUNT, new Object[]{map.get("candidate_id")}, Integer.class);			
						String SQL_DOWNLOAD_COUNT = "select count(candidateId) from hfj_job_planDeductionHistory where type='resumeDownload' and candidateId=?";
						@SuppressWarnings("deprecation")
						Integer downloadCount = jdbctemplate.queryForObject(SQL_DOWNLOAD_COUNT, new Object[]{map.get("candidate_id")}, Integer.class);			
						candidatesDetails.setCandidateViews(String.valueOf(viewsCount));
						candidatesDetails.setCandidateDownload(String.valueOf(downloadCount));
						if(map.get("last_login")!=null)
						{
							String inputDate = map.get("last_login").toString().split("T")[0];
							DateTimeFormatter inputFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
						    DateTimeFormatter outputFormatter = DateTimeFormatter.ofPattern("dd MMM yyyy");
						    
						    LocalDate date = LocalDate.parse(inputDate, inputFormatter);
					        String formattedDate = date.format(outputFormatter);
					        candidatesDetails.setLastActiveDate(formattedDate);
						}else
						{
							String inputDate = map.get("created_date").toString().split("T")[0];
							DateTimeFormatter inputFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
						    DateTimeFormatter outputFormatter = DateTimeFormatter.ofPattern("dd MMM yyyy");
						    
						    LocalDate date = LocalDate.parse(inputDate, inputFormatter);
					        String formattedDate = date.format(outputFormatter);
					        candidatesDetails.setLastActiveDate(formattedDate);
						}
						String SQL_SEARCH_candidate = 
							        "select count(candidateId) from hfj_job_planDeductionHistory where type='phoneNumber' and companyId=? and candidateId=?";
						Integer count = jdbctemplate.queryForObject(SQL_SEARCH_candidate, new Object[]{folderdetails.getCompanyId(), map.get("candidate_id")}, Integer.class);			
						if(count>0)
						{
							candidatesDetails.setTickMark("1");
						}else
						{
							candidatesDetails.setTickMark("0");
						}
						folderDetailsCandidates.add(candidatesDetails);
					}
					resp.setFolderCandidateDetais(folderDetailsCandidates);
					response.setErrors(new APIErrorModel("0000","fetched Suceesfully"));
				}else
				{
					log.info(out.get("sp_status"));
					log.info(out.get("message"));
					response.setErrors(new APIErrorModel("1111", "Please Try again later!!"));
					throw new CustomException("Please Try again later!!");
				}
				response.setData(resp);
		} catch (Exception e) {
			e.printStackTrace();
			log.info("Exception is occured in getCandidatesDeailsInFolder"+e.getMessage());
			// TODO: handle exception
		}
		return response;
	}
	
	private static String formatSalary(double salary) {
		if (salary >= 100000) {
			return String.format("%.0f LPA", salary / 100000); // Format salary as LPA if it's over 1 lakh
		} else {
			return String.format("%.0f", salary); // Use the raw salary if it's less than 1 lakh
		}
	}



	@Override
	public ServiceResponseWrapperModel<SearchResp> deletefolder(SearchReq searchreq) {
		// TODO Auto-generated method stub
		ServiceResponseWrapperModel<SearchResp> response= new ServiceResponseWrapperModel<>();
		ResponseModel resp = new ResponseModel();
		try {
			SimpleJdbcCall simpleJdbcCall = new SimpleJdbcCall(jdbctemplate);
			SqlParameterSource in = new MapSqlParameterSource().addValue("Json_data", new JSONObject(searchreq)).addValue("flag", "deletefolder");
			
			Map<String, Object> out = simpleJdbcCall.withProcedureName("HFJ_FOLDER_GET_DETAILS").execute(in);
			log.info(out);
			log.info(out.get("sp_status"));
			log.info(out.get("message"));
			
			if ((Integer) out.get("sp_status") == 0) {
				
				response.setErrors(new APIErrorModel("0000", "Saved Sucessfully"));
			} else {
				log.info(out.get("sp_status"));
				log.info(out.get("message"));
				response.setErrors(new APIErrorModel("1111", "Please Try again later!!"));
				throw new CustomException("Please Try again later!!");
			}
			
		} catch (Exception e) {
			e.printStackTrace();
			log.info("Exception is occured in deletefolder "+e.getMessage());
			// TODO: handle exception
		}
		return response;
	}

}
