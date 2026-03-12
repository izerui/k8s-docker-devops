package gitlab.aws;

import org.gitlab4j.api.GitLabApi;
import org.gitlab4j.api.GitLabApiException;
import org.gitlab4j.api.models.Project;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.util.List;

/**
 * @author liuyuhua
 * @date 2022/4/14
 */
public class GitMigrate {

    private String sourceGitUrl = "http://YOUR_GITLAB_HOST";
    private String sourceGitPrivateToken = "YOUR_PRIVATE_TOKEN";

    @Test
    public void listProjects() throws IOException, GitLabApiException {
        GitLabApi gitLabApi = new GitLabApi(sourceGitUrl, sourceGitPrivateToken);
        List<Project> projects = gitLabApi.getProjectApi().getProjects();
        for (Project project : projects) {
            System.out.println(project.getPathWithNamespace());
        }

    }
}
