package com.comunus.hungryForJobCore.service.employeerService;

import com.comunus.hungryForJobCore.employeer.Model.JobPosting;
import com.comunus.hungryForJobCore.model.JobPlan;
import com.comunus.hungryForJobCore.model.ResponseModel;
import com.comunus.hungryForJobCore.model.ServiceResponseWrapperModel;

public interface JobPostingEmployerService {

	ServiceResponseWrapperModel<ResponseModel> saveJobPost(JobPosting jobPost);

	ServiceResponseWrapperModel<ResponseModel> jobPost();

	ServiceResponseWrapperModel<ResponseModel> fetchSkillFramework(JobPosting jobPost);

	ServiceResponseWrapperModel<ResponseModel> saveJobPostInternship(JobPosting jobPost);

	ServiceResponseWrapperModel<ResponseModel> searchCandidates(String userid);

	ServiceResponseWrapperModel<ResponseModel> saveJobPlan(JobPlan jobPlan);

	ServiceResponseWrapperModel<ResponseModel> employerDownloadResume(JobPosting jobPlan);

}
