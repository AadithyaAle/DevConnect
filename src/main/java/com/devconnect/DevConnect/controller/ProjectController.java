package com.devconnect.DevConnect.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;

import java.util.List;
import java.util.Map;

public class ProjectController {

    private final ProjectService projectService;

    public ProjectController(ProjectService projectService){}
    @GetMapping("/developers/{id}")
    public responseEntity<List<Project>>getProjectByDeveloperId;

    @PostMapping
    public responseEnntity<Project>createProject(@RequestBody)
}
