package com.example.airecommendation.service;


import com.example.airecommendation.models.Response.IamResponse;
import com.example.airecommendation.models.Response.AISearchResponse;
import com.example.airecommendation.models.dto.request.AISearchRequest;

public interface AIService {
    IamResponse<AISearchResponse> search(AISearchRequest request);
}
