package gitlab;

import com.google.common.base.Predicates;
import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import okhttp3.*;
import org.apache.commons.io.FileUtils;
import org.gitlab4j.api.GitLabApiException;
import org.junit.jupiter.api.Test;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * @author liuyuhua
 * @date 2022/4/13
 */
public class GitLab {

    private String oldGitlabHost = "http://YOUR_OLD_GITLAB_HOST";
    private String oldPrivateToken = "YOUR_OLD_PRIVATE_TOKEN";

    private String newGitlabHost = "http://YOUR_NEW_GITLAB_HOST";
    private String newPrivateToken = "YOUR_NEW_PRIVATE_TOKEN";
    private Gson gson = new Gson();
    private OkHttpClient okHttpClient = new OkHttpClient();

    /**
     * 读取gitlab的工程，并写入到 projects.txt 文件中
     * 旧的gitlab api参考： http://YOUR_NEW_GITLAB_HOST/help/api/README.md
     *
     * @throws IOException
     */
    @Test
    public void writeProjects() throws IOException {
        // http://YOUR_OLD_GITLAB_HOST/profile/account
        List<String> projects = new ArrayList<>();
        int page = 1;
        boolean continueFetch = true;
        while (continueFetch) {
            String projects_url = String.format(oldGitlabHost + "/api/v3/projects/all?page=%s&per_page=%s&private_token=%s", page, 100, oldPrivateToken);
            Call call = okHttpClient.newCall(
                    new Request.Builder().get()
                            .url(projects_url)
                            .build()
            );
            Response execute = call.execute();
            String string = execute.body().string();
            JsonArray jsonElements = gson.fromJson(string, JsonArray.class);
            if (jsonElements.size() == 0) {
                continueFetch = false;
            } else {
                for (JsonElement jsonElement : jsonElements) {
                    JsonObject job = (JsonObject) jsonElement;
                    String projectName = job.getAsJsonPrimitive("path_with_namespace").getAsString() + ".git";
                    System.out.println(projectName);
                    projects.add(projectName);
                }
                page++;
            }
        }
        Collections.sort(projects);
        FileUtils.writeLines(new File("src/test/java/gitlab/projects.txt"), projects);
    }

    /**
     * 同步用户
     *
     * @throws IOException
     */
    @Test
    public void synUsers() throws IOException, GitLabApiException {
//        GitLabApi gitLabApi = new GitLabApi(GitLabApi.ApiVersion.V3, oldGitlabHost, oldPrivateToken);
//        for (User user : gitLabApi.getUserApi().getUsers()) {
//            System.out.println(user.getName());
//        }

        int page = 1;
        boolean continueFetch = true;
        while (continueFetch) {
            // http://YOUR_OLD_GITLAB_HOST/help/api/users.md
            String user_url = String.format(oldGitlabHost + "/api/v3/users?page=%s&per_page=%s&private_token=%s", page, 100, oldPrivateToken);
            Call call = okHttpClient.newCall(
                    new Request.Builder().get()
                            .url(user_url)
                            .build()
            );
            Response execute = call.execute();
            String string = execute.body().string();
            JsonArray jsonElements = gson.fromJson(string, JsonArray.class);
            if (jsonElements.size() == 0) {
                continueFetch = false;
            } else {
                for (JsonElement jsonElement : jsonElements) {
                    JsonObject job = (JsonObject) jsonElement;
                    System.out.println(job.toString());
                    this.createUser(job);
                }
                page++;
            }
        }
    }

    // 创建用户
    private void createUser(JsonObject job) throws IOException {
        if (job.getAsJsonPrimitive("username").getAsString().equals("serv")) {
            return;
        }
        Call call = okHttpClient.newCall(
                new Request.Builder()
                        .url(String.format(newGitlabHost + "/api/v4/users?private_token=%s", newPrivateToken))
                        .post(
                                new FormBody.Builder()
                                        .add("email", job.getAsJsonPrimitive("email").getAsString())
                                        .add("name", job.getAsJsonPrimitive("name").getAsString())
                                        .add("username", job.getAsJsonPrimitive("username").getAsString())
                                        .add("admin", String.valueOf(job.getAsJsonPrimitive("is_admin").getAsBoolean()))
                                        .add("password", "YunJi.1234")
                                        .build()
                        )
                        .build()
        );
        Response execute = call.execute();
        String string = execute.body().string();
        System.out.println("---> " + string);
    }

    /**
     * 修改用户
     *
     * @throws IOException
     */
    @Test
    public void modifyNewUser() throws IOException {
        int page = 1;
        boolean continueFetch = true;
        while (continueFetch) {
            // http://YOUR_NEW_GITLAB_HOST/help/api/users.md#list-users
            String user_url = String.format(newGitlabHost + "/api/v4/users?page=%s&per_page=%s&private_token=%s", page, 100, newPrivateToken);
            Call call = okHttpClient.newCall(
                    new Request.Builder().get()
                            .url(user_url)
                            .build()
            );
            Response execute = call.execute();
            String string = execute.body().string();
            JsonArray jsonElements = gson.fromJson(string, JsonArray.class);
            if (jsonElements.size() == 0) {
                continueFetch = false;
            } else {
                for (JsonElement jsonElement : jsonElements) {
                    JsonObject job = (JsonObject) jsonElement;
                    this.updateUserAvatar(job);
                    if (Predicates.<JsonObject>and(
                            input -> !input.getAsJsonPrimitive("username").getAsString().equals("ghost"),
                            input -> !input.getAsJsonPrimitive("username").getAsString().equals("support-bot"),
                            input -> !input.getAsJsonPrimitive("username").getAsString().equals("root"),
                            input -> !input.getAsJsonPrimitive("username").getAsString().equals("serv")
                    ).test(job)) {
                        System.out.println(job.toString());
                        this.canNotCreateGroup(job);
                    }
                }
                page++;
            }
        }
    }

    // http://YOUR_NEW_GITLAB_HOST/help/api/users.md#user-modification
    // 取消创建分组的权限
    private void updateUserAvatar(JsonObject job) throws IOException {
        String userId = job.getAsJsonPrimitive("id").getAsString();
        File file = new File("src/test/java/gitlab/avatar/aratar_" + userId + ".jpg");
        Call call = okHttpClient.newCall(
                new Request.Builder()
                        .url(String.format(newGitlabHost + "/api/v4/users/%s?private_token=%s", userId, newPrivateToken))
                        .put(
                                new MultipartBody.Builder()
                                        .addFormDataPart("id", userId)
                                        .addFormDataPart("avatar", "aratar_" + userId + ".jpg", RequestBody.create(MediaType.parse("image/jpg"), file))
                                        .build()
                        )
                        .build()
        );
        Response execute = call.execute();
        String string = execute.body().string();
        System.out.println("更新头像---> " + string);
    }

    // http://YOUR_NEW_GITLAB_HOST/help/api/users.md#user-modification
    // 取消创建分组的权限
    private void canNotCreateGroup(JsonObject job) throws IOException {
        String userId = job.getAsJsonPrimitive("id").getAsString();
        Call call = okHttpClient.newCall(
                new Request.Builder()
                        .url(String.format(newGitlabHost + "/api/v4/users/%s?private_token=%s", userId, newPrivateToken))
                        .put(
                                new FormBody.Builder()
                                        .add("id", userId)
                                        .add("can_create_group", "false")
                                        .add("skip_reconfirmation", "true")
                                        .add("external", "false")
                                        .build()
                        )
                        .build()
        );
        Response execute = call.execute();
        String string = execute.body().string();
        System.out.println("取消group权限---> " + string);
    }


    @Test
    public void sortProjects() throws IOException {
        File file = new File("src/test/java/gitlab/projects.txt");
        List<String> lines = FileUtils.readLines(file, StandardCharsets.UTF_8);
        Collections.sort(lines);
        FileUtils.writeLines(file, lines);
    }




    // ==========================    新仓库 操作

    /**
     * 读取YOUR_NEW_GITLAB_HOST的工程，并写入到 projects.txt 文件中,并排序
     *
     * @throws IOException
     */
    @Test
    public void readProjectsFor233() throws IOException {
        List<String> projects = new ArrayList<>();
        int page = 1;
        boolean continueFetch = true;
        while (continueFetch) {
            String projects_url = String.format(newGitlabHost + "/api/v4/projects?page=%s&per_page=%s&private_token=%s", page, 100, newPrivateToken);
            Call call = okHttpClient.newCall(
                    new Request.Builder().get()
                            .url(projects_url)
                            .build()
            );
            Response execute = call.execute();
            String string = execute.body().string();
            JsonArray jsonElements = gson.fromJson(string, JsonArray.class);
            if (jsonElements.size() == 0) {
                continueFetch = false;
            } else {
                for (JsonElement jsonElement : jsonElements) {
                    JsonObject job = (JsonObject) jsonElement;
                    String projectName = job.getAsJsonPrimitive("path_with_namespace").getAsString() + ".git";
                    System.out.println(projectName);
                    projects.add(projectName);
                }
                page++;
            }
        }
        Collections.sort(projects);
        FileUtils.writeLines(new File("src/test/java/gitlab/projects.txt"), projects);
    }

}
