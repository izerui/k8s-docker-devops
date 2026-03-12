package templates;

import com.github.jknack.handlebars.Context;
import com.github.jknack.handlebars.Handlebars;
import com.github.jknack.handlebars.Template;
import com.github.jknack.handlebars.helper.ConditionalHelpers;
import com.github.jknack.handlebars.helper.StringHelpers;
import org.apache.commons.io.FileUtils;
import org.junit.jupiter.api.Test;
import org.springframework.core.io.ClassPathResource;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

/**
 * @author liuyuhua
 * @date 2022/3/29
 */
public class HandlebarsTests {

    private final static Handlebars HANDLEBARS;

    static {
        HANDLEBARS = new Handlebars();
        HANDLEBARS.registerHelper("equals", (context, options) -> {
            return Objects.equals(context, options.param(0)) ? options.fn() : options.inverse();
        });
        HANDLEBARS.registerHelpers(ConditionalHelpers.class);
        HANDLEBARS.registerHelpers(StringHelpers.class);
    }

    @Test
    public void test01() throws IOException {
        Template template = HANDLEBARS.compileInline("/cluster/{{CLUSTER_NAME}}/template/{{NAME_SPACE}}/{{TYPE}}/{{KIND_NAME}}.yaml");
        Map<String, Object> variables = new HashMap<>();
        variables.put("CLUSTER_NAME", "awws");
        String apply = template.apply(Context.newContext(variables));
        System.out.println(apply);
    }

    @Test
    public void test02() throws IOException {
        ClassPathResource classPathResource = new ClassPathResource("/templates/Deployment.yaml");
        String templateContent = FileUtils.readFileToString(classPathResource.getFile(), StandardCharsets.UTF_8);
        Template template = HANDLEBARS.compileInline(templateContent);
    }

    @Test
    public void testEquals() throws IOException {
        String tpl = "servicemesh.kubesphere.io/enabled: 'sss'\n" +
                "  {{~#eq app 'admin-server'}}\n" +
                "  name: admin-server-service\n" +
                "  {{~else eq app 'fff'}}\n" +
                "  name: fff\n" +
                "  {{~else}}\n" +
                "  name: elseddd\n" +
                "  {{~/eq}}\n" +
                "spec:";
        Template template = HANDLEBARS.compileInline(tpl);
        String app = template.apply(new HashMap<>() {{
            put("app", "sss");
        }});

        System.out.println(app);
    }
}
