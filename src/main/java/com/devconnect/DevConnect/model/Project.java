package com.devconnect.DevConnect.model;
import java.util.List;
import java.time.LocalDateTime;

public class Project {
    private long projectId;
    private String projectTitle;
    private String description;
    private List<String>skills;
    private Long ownerId;
    private String githubURl;
    private List<Long> members;
    private LocalDateTime createdAt;

    public Long getProjectID(){
        return projectId;
    }
    public void setProjectId(Long projectId){
        this.projectId=projectId;
    }
    public String getProjectTitle(){
        return projectTitle;
    }
    public void setProjectTitle(String ProjectTitle){
        this.projectTitle=projectTitle;
    }
    public String getDescription(){return description;}
    public void setDescription(String description){this.description=description; }
    public List<String> getSkills() {
        return skills;
    }
    public void setSkills(List<String>skills){
        this.skills=skills;
    }
    public Long getOwnerId(){return ownerId;}
    public void setOwnerId(Long ownerId) {this.ownerId = ownerId; }
    public String getGithubURl(){return githubURl;}
    public void setGithubURl(String githubURl){this.githubURl=githubURl;}
    public List<Long> getMembers() {
        return members;
    }
    public void setMembers(List<Long> members) {this.members = members; }
    public LocalDateTime getCreatedAt() {return createdAt;}
    public void setCreatedAt(LocalDateTime createdAt) {this.createdAt = createdAt; }
}




