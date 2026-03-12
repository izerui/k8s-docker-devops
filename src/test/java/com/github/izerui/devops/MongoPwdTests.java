package com.github.izerui.devops;


import com.google.common.collect.Lists;
import org.apache.commons.text.StringSubstitutor;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class MongoPwdTests {

    List<String> databases = Lists.newArrayList(
            "bboss",
            "bulletin",
            "code2",
            "config",
            "crm",
            "development",
            "documentary_note",
            "esms",
            "file_template",
            "finance",
            "hr",
            "mail-center",
            "message",
            "process",
            "proofing",
            "purchase_note",
            "rbac",
            "sale",
            "warehouse",
            "yeepay"
    );

    @Test
    public void generatePwd() {
        String createUserTplQL = "use ${database}\n" +
                "db.getSiblingDB(\"${database}\").dropUser(\"${user}\")\n" +
                "db.createUser(\n" +
                "   {\n" +
                "     user: \"${user}\",\n" +
                "     pwd: \"${password}\",\n" +
                "     roles: [{\"role\":\"readWrite\",\"db\":\"${database}\"}],\n" +
                "   }\n" +
                ")\n";
        String createRestoreTplQL = "sudo ./mongodb-database-tools/bin/mongorestore -h aws-mongo.cluster-c9kne8lrldzm.docdb.cn-northwest-1.amazonaws.com.cn:27017 -d ${database} /home/ssm-user/mongo_backup/export/${database} --username ${user} --password ${password}";
        String dbUriQL = "mongodb://${user}:${password}@aws-mongo.cluster-c9kne8lrldzm.docdb.cn-northwest-1.amazonaws.com.cn:27017/${database}?retrywrites=false";
        List<String> dbUsers = new ArrayList<>();
        List<String> dbUris = new ArrayList<>();
        List<String> restoreQLs = new ArrayList<>();
        RandomAlphaNumericGenerator randomAlphaNumericGenerator = new RandomAlphaNumericGenerator(11);
        System.out.println("======= 这里在mongodb-shell中运行以创建用户");
        for (String database : databases) {
            Map<String, String> variables = new HashMap<>();
            variables.put("database", database);
            variables.put("user", database);
            variables.put("password", randomAlphaNumericGenerator.nextString());
            System.out.println(new StringSubstitutor(variables).replace(createUserTplQL));
            restoreQLs.add(new StringSubstitutor(variables).replace(createRestoreTplQL));
            dbUris.add(new StringSubstitutor(variables).replace(dbUriQL));
            dbUsers.add(database + "        " + variables.get("password"));
        }

        System.out.println("======= 这里发送给开发人员修改连接串");
        for (String dbUser : dbUsers) {
            System.out.println(dbUser);
        }

        System.out.println();
        System.out.println();

        System.out.println("======= 这里发送给开发人员的连接串");
        for (String uris : dbUris) {
            System.out.println(uris);
        }

        System.out.println();
        System.out.println();

        System.out.println("======= 这里需要在恢复mongodb的机器上运行恢复脚本");
        for (String restoreQL : restoreQLs) {
            System.out.println(restoreQL);
        }
    }
}
