package com.example.api.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.example.api.models.usermodel;
import com.example.api.service.userservice;

import org.springframework.ui.Model;

@Controller
public class UiController {

  private final userservice service;

  public UiController(userservice service) {
    this.service = service;
  }

  @GetMapping("/")
  public String index() {
    return "index";
  }

  @PostMapping(path = "/submit", consumes = "application/x-www-form-urlencoded")
  public String submit(@RequestParam String request, Model model) {
    usermodel saved = service.processAndSave(request, null);
    model.addAttribute("request", saved.getRequest());
    model.addAttribute("response", saved.getResponse());
    return "result";
  }
}
