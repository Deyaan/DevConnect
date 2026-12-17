package com.devconnect.DevConnect.dto.developer;

import tools.jackson.databind.JsonNode;

public class PatchDeveloperRequestDTO {

    private JsonNode name;
    private JsonNode email;
    private JsonNode phoneNumber;
    private JsonNode bio;
    private JsonNode githubUrl;
    private JsonNode linkedInUrl;
    private JsonNode yearsOfExperience;
    private JsonNode skillIds;

    public JsonNode getName() {
        return name;
    }

    public void setName(JsonNode name) {
        this.name = name;
    }

    public JsonNode getEmail() {
        return email;
    }

    public void setEmail(JsonNode email) {
        this.email = email;
    }

    public JsonNode getPhoneNumber() {
        return phoneNumber;
    }

    public void setPhoneNumber(JsonNode phoneNumber) {
        this.phoneNumber = phoneNumber;
    }

    public JsonNode getBio() {
        return bio;
    }

    public void setBio(JsonNode bio) {
        this.bio = bio;
    }

    public JsonNode getGithubUrl() {
        return githubUrl;
    }

    public void setGithubUrl(JsonNode githubUrl) {
        this.githubUrl = githubUrl;
    }

    public JsonNode getLinkedInUrl() {
        return linkedInUrl;
    }

    public void setLinkedInUrl(JsonNode linkedInUrl) {
        this.linkedInUrl = linkedInUrl;
    }

    public JsonNode getYearsOfExperience() {
        return yearsOfExperience;
    }

    public void setYearsOfExperience(JsonNode yearsOfExperience) {
        this.yearsOfExperience = yearsOfExperience;
    }

    public JsonNode getSkillIds() {
        return skillIds;
    }

    public void setSkillIds(JsonNode skillIds) {
        this.skillIds = skillIds;
    }
}
