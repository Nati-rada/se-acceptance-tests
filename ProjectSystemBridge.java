package acceptance;

import java.util.List;

class SubmissionResult {
    private final boolean success;
    private final String projectCode;
    private final String status;
    private final boolean emailSent;
    private final String message;

    public SubmissionResult(boolean success, String projectCode, String status, boolean emailSent, String message) {
        this.success = success;
        this.projectCode = projectCode;
        this.status = status;
        this.emailSent = emailSent;
        this.message = message;
    }

    public boolean isSuccess() { return success; }
    public String getProjectCode() { return projectCode; }
    public String getStatus() { return status; }
    public boolean isEmailSent() { return emailSent; }
    public String getMessage() { return message; }
}

class RegistrationResult {
    private final boolean success;
    private final String accessCode;
    private final String message;

    public RegistrationResult(boolean success, String accessCode, String message) {
        this.success = success;
        this.accessCode = accessCode;
        this.message = message;
    }

    public boolean isSuccess() { return success; }
    public String getAccessCode() { return accessCode; }
    public String getMessage() { return message; }
}

interface ProjectSystemBridge {
    void resetSystem();
    void registerApprovedSupervisor(String supervisorName, int currentProjectsCount);
    void registerStudentWithExistingProject(String studentId, String existingProjectCode);
    void setDatabaseAvailable(boolean available);

    SubmissionResult proposeProject(
            String projectName,
            String description,
            int estimatedHours,
            String firstName,
            String lastName,
            String email,
            String phone,
            String organization
    );

    void approveProject(String projectCode);

    RegistrationResult registerToProject(
            String projectCode,
            List<String> studentIds,
            String supervisorName
    );
}

class ProjectSystemProxyBridge implements ProjectSystemBridge {
    @Override
    public void resetSystem() {
    }

    @Override
    public void registerApprovedSupervisor(String supervisorName, int currentProjectsCount) {
    }

    @Override
    public void registerStudentWithExistingProject(String studentId, String existingProjectCode) {
    }

    @Override
    public void setDatabaseAvailable(boolean available) {
    }

    @Override
    public SubmissionResult proposeProject(
            String projectName, String description, int estimatedHours,
            String firstName, String lastName, String email, String phone, String organization) {
        return new SubmissionResult(false, null, null, false, "Not implemented yet");
    }

    @Override
    public void approveProject(String projectCode) {
    }

    @Override
    public RegistrationResult registerToProject(
            String projectCode, List<String> studentIds, String supervisorName) {
        return new RegistrationResult(false, null, "Not implemented yet");
    }
}
