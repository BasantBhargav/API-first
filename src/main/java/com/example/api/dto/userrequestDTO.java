package com.example.api.dto;

public class userrequestDTO {
  private String apiKey;
  private String request;

  public userrequestDTO() {
  }

  public String getApiKey() {
    return apiKey;
  }

  public void setApiKey(String apiKey) {
    this.apiKey = apiKey;
  }

  public String getRequest() {
    return request;
  }

  public void setRequest(String request) {
    this.request = request;
  }
}
