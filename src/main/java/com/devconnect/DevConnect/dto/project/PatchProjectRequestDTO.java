package com.devconnect.DevConnect.dto.project;

import tools.jackson.databind.JsonNode;

public class PatchProjectRequestDTO {

    private JsonNode projectTitle;
    private JsonNode description;
    private JsonNode ownerId;
    private JsonNode githubUrl;
    private JsonNode skillIds;

    public JsonNode getProjectTitle() {
        return projectTitle;
    }

    public void setProjectTitle(JsonNode projectTitle) {
        this.projectTitle = projectTitle;
    }

    public JsonNode getDescription() {
        return description;
    }

    public void setDescription(JsonNode description) {
        this.description = description;
    }

    public JsonNode getOwnerId() {
        return ownerId;
    }

    public void setOwnerId(JsonNode ownerId) {
        this.ownerId = ownerId;
    }

    public JsonNode getGithubUrl() {
        return githubUrl;
    }

    public void setGithubUrl(JsonNode githubUrl) {
        this.githubUrl = githubUrl;
    }

    public JsonNode getSkillIds() {
        return skillIds;
    }

    public void setSkillIds(JsonNode skillIds) {
        this.skillIds = skillIds;
    }
}
