package com.github.izerui.devops.context;

import com.google.gson.JsonElement;
import com.google.gson.JsonPrimitive;
import com.google.gson.JsonSerializationContext;
import com.google.gson.JsonSerializer;
import com.google.gson.annotations.JsonAdapter;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.NestedConfigurationProperty;

import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Slf4j
@Data
@ConfigurationProperties(prefix = "devops")
public class DevopsProperties {
    @NestedConfigurationProperty
    private Registry localRegistry = new Registry();
    @NestedConfigurationProperty
    private Registry prodRegistry = new Registry();
    private GitProperties git;
    private String tmpdir;
    private AuthorizePermission permission;
    private Aws aws;
    // 发布成功要通知的企业微信 k:clusterName  v:wxTenantId
    private Map<String, String> clusterNotify;
    // 可以授权的企业微信userId数组，其他只能查询
    private List<String> userIds;

    public Registry getRegistry(String clusterName) {
        if (clusterName.equals("local")) {
            return localRegistry;
        } else {
            return prodRegistry;
        }
    }

    @Data
    public static class GitProperties {

        private String path;
        private String url;
        private String branch;
        @JsonAdapter(value = SecretJsonSerializer.class)
        private String username;
        @JsonAdapter(value = SecretJsonSerializer.class)
        private String email;
        @JsonAdapter(value = SecretJsonSerializer.class)
        private String password;
    }

    @Data
    public static class Registry {
        private String group;
        @JsonAdapter(value = SecretJsonSerializer.class)
        private String username;
        @JsonAdapter(value = SecretJsonSerializer.class)
        private String password;

    }

    @Data
    public static class Aws {
        private String appId;
        @JsonAdapter(value = SecretJsonSerializer.class)
        private String appSecret;
        private String eksName;
        private String eksEndPoint;
    }

    @Data
    public static class AuthorizePermission {
        // 要校验授权的发布集群名称
        private List<String> authorizeClusterNames;
        // 授权30分钟
        private String permissionEvent30Key;
        // 授权一个小时
        private String permissionEvent60Key;
        // 授权2个小时
        private String permissionEvent120Key;
        // 授权4个小时
        private String permissionEvent240Key;
        // 授权6个小时
        private String permissionEvent360Key;
        // 撤回授权事件key
        private String refuseEventKey;
        // 查询授权状态
        private String queryEventKey;
        // 可以授权的用户集合
        private List<String> userNames = new ArrayList<>();

        /**
         * 是否是授权事件
         *
         * @param eventKey
         * @return
         */
        public boolean isPermissionEvent(String eventKey) {
            return permissionEvent30Key.equals(eventKey)
                    || permissionEvent60Key.equals(eventKey)
                    || permissionEvent120Key.equals(eventKey)
                    || permissionEvent240Key.equals(eventKey)
                    || permissionEvent360Key.equals(eventKey);
        }

        /**
         * 查询事件
         *
         * @param eventKey
         * @return
         */
        public boolean isQueryEvent(String eventKey) {
            return queryEventKey.equals(eventKey);
        }

        /**
         * 撤回事件
         *
         * @param eventKey
         * @return
         */
        public boolean isRefuseEvent(String eventKey) {
            return refuseEventKey.equals(eventKey);
        }

        /**
         * 获取授权的分钟数
         *
         * @param eventKey
         * @return
         */
        public Integer getMinutes(String eventKey) {
            Integer minutes = 30;
            if (eventKey.equals(this.getPermissionEvent30Key())) {
                minutes = 30;
            } else if (eventKey.equals(this.getPermissionEvent60Key())) {
                minutes = 60;
            } else if (eventKey.equals(this.getPermissionEvent120Key())) {
                minutes = 120;
            } else if (eventKey.equals(this.getPermissionEvent240Key())) {
                minutes = 240;
            } else if (eventKey.equals(this.getPermissionEvent360Key())) {
                minutes = 360;
            }
            return minutes;
        }
    }


    public static class SecretJsonSerializer implements JsonSerializer<String> {
        @Override
        public JsonElement serialize(String src, Type typeOfSrc, JsonSerializationContext context) {
            return new JsonPrimitive("***");
        }
    }

}
