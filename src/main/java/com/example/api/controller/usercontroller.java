package com.example.api.controller;

import java.util.List;
import java.util.Optional;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.api.models.usermodel;
import com.example.api.service.userservice;
import com.example.api.dto.userrequestDTO;

@RestController
@RequestMapping("/users")
public class usercontroller {
  private final userservice service;

  public usercontroller(userservice service) {
    this.service = service;
  }

  @PostMapping
  public usermodel addrequest(@RequestBody usermodel usermodel) {
    return service.addrequest(usermodel);
  }

  @GetMapping
  public List<usermodel> getAll() {
    return service.getAll();
  }

  @GetMapping("/{id}")
  public ResponseEntity<usermodel> getById(@PathVariable String id) {
    Optional<usermodel> opt = service.getById(id);
    return opt.map(ResponseEntity::ok).orElseGet(() -> ResponseEntity.notFound().build());
  }

  @PutMapping("/{id}")
  public ResponseEntity<usermodel> update(@PathVariable String id, @RequestBody usermodel usermodel) {
    usermodel updated = service.update(id, usermodel);
    return ResponseEntity.ok(updated);
  }

  @DeleteMapping("/{id}")
  public ResponseEntity<Void> delete(@PathVariable String id) {
    service.deleteById(id);
    return ResponseEntity.noContent().build();
  }

  // --- UI endpoints for Gemini form ---
  @GetMapping(path = "/../", produces = "text/html")
  public String rootRedirect() {
    return "redirect:/";
  }

  @GetMapping(path = "/form", produces = "text/html")
  public String form() {
    return "index";
  }

  @PostMapping(path = "/submit", consumes = "application/x-www-form-urlencoded")
  public String submit(userrequestDTO dto, org.springframework.ui.Model model) {
    usermodel saved = service.processAndSave(dto.getRequest(), dto.getApiKey());
    model.addAttribute("request", saved.getRequest());
    model.addAttribute("response", saved.getResponse());
    return "result";
  }

}
