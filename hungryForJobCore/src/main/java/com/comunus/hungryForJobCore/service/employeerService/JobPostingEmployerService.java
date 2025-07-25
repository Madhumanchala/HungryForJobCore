package com.comunus.hungryForJobCore.service.employeerService;

import com.comunus.hungryForJobCore.employeer.Model.JobPosting;
import com.comunus.hungryForJobCore.employeer.Model.companyProfiledetails;
import com.comunus.hungryForJobCore.model.JobPlan;
import com.comunus.hungryForJobCore.model.ResponseModel;
import com.comunus.hungryForJobCore.model.ServiceResponseWrapperModel;

public interface JobPostingEmployerService {

	ServiceResponseWrapperModel<ResponseModel> saveJobPost(JobPosting jobPost);

	ServiceResponseWrapperModel<ResponseModel> jobPost(JobPosting jobPost);

	ServiceResponseWrapperModel<ResponseModel> fetchSkillFramework(JobPosting jobPost);

	ServiceResponseWrapperModel<ResponseModel> saveJobPostInternship(JobPosting jobPost);

	ServiceResponseWrapperModel<ResponseModel> searchCandidates(companyProfiledetails companyProfiledetails);

	ServiceResponseWrapperModel<ResponseModel> saveJobPlan(JobPlan jobPlan);

	ServiceResponseWrapperModel<ResponseModel> employerDownloadResume(JobPosting jobPlan);

	ServiceResponseWrapperModel<ResponseModel> managejobpost(JobPosting jobpost);

	ServiceResponseWrapperModel<ResponseModel> editjobpost(JobPosting jobpost);

	ServiceResponseWrapperModel<ResponseModel> updatejobost(JobPosting jobpost);

	ServiceResponseWrapperModel<ResponseModel> managejobpostview(JobPosting jobpost);

	ServiceResponseWrapperModel<ResponseModel> changeCandidateStatusjob(JobPosting jobpost);

	ServiceResponseWrapperModel<ResponseModel> managejobinfo(JobPosting jobpost);

	public ServiceResponseWrapperModel<ResponseModel> editinternshippost(JobPosting jobpost);

}
