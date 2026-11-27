package com.smarthire.util;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.regex.Pattern;

/**
 * Dictionary-based skill detector. Finds known skills (by name or alias) in free text.
 * Works on untrusted text and never executes or interprets it.
 * Limitation: only skills present in the catalog below can be found.
 */
public final class SkillExtractor {

    private record Entry(String canonical, List<Pattern> patterns) {}

    private static final List<Entry> ENTRIES = new ArrayList<>();

    private static void add(String canonical, String... aliases) {
        List<Pattern> patterns = new ArrayList<>();
        List<String> all = new ArrayList<>();
        all.add(canonical);
        for (String a : aliases) all.add(a);
        for (String alias : all) {
            String regex = "(?<![a-z0-9+#.])" + Pattern.quote(alias.toLowerCase()) + "(?![a-z0-9+#])";
            patterns.add(Pattern.compile(regex, Pattern.CASE_INSENSITIVE));
        }
        ENTRIES.add(new Entry(canonical, patterns));
    }

    static {
        // Languages
        add("Java");
        add("Python");
        add("JavaScript", "js", "ecmascript");
        add("TypeScript");
        add("C++");
        add("C#", "csharp");
        add("Go", "golang");
        add("Rust");
        add("Kotlin");
        add("Swift");
        add("PHP");
        add("Ruby");
        add("Scala");
        add("R", "r programming");
        add("SQL");
        add("Bash", "shell scripting");
        add("MATLAB");
        add("Dart");
        // Web
        add("HTML", "html5");
        add("CSS", "css3");
        add("React", "reactjs", "react.js");
        add("Angular", "angularjs");
        add("Vue", "vue.js", "vuejs");
        add("Next.js", "nextjs");
        add("Node.js", "nodejs");
        add("Express", "express.js", "expressjs");
        add("Tailwind CSS", "tailwind");
        add("Bootstrap");
        add("jQuery");
        add("REST API", "rest", "restful", "rest apis", "restful api", "restful apis");
        add("GraphQL");
        // Backend frameworks
        add("Spring Boot", "springboot", "spring framework", "spring mvc", "spring security");
        add("Hibernate");
        add("JPA", "spring data jpa");
        add("Django");
        add("Flask");
        add("FastAPI");
        add(".NET", "dotnet", "asp.net");
        add("Microservices", "microservice");
        // Databases
        add("MySQL");
        add("PostgreSQL", "postgres");
        add("MongoDB", "mongo");
        add("Redis");
        add("SQLite");
        add("Oracle", "oracle db");
        add("Firebase");
        add("Elasticsearch");
        add("DynamoDB");
        // Cloud and DevOps
        add("AWS", "amazon web services");
        add("Azure");
        add("GCP", "google cloud");
        add("Docker");
        add("Kubernetes", "k8s");
        add("Git");
        add("GitHub");
        add("GitLab");
        add("CI/CD", "ci cd");
        add("Jenkins");
        add("Linux");
        add("Terraform");
        add("Ansible");
        add("Nginx");
        // Data and ML
        add("Machine Learning");
        add("Deep Learning");
        add("NLP", "natural language processing");
        add("Computer Vision");
        add("TensorFlow");
        add("PyTorch");
        add("Keras");
        add("Scikit-learn", "sklearn", "scikit learn");
        add("Pandas");
        add("NumPy");
        add("Matplotlib");
        add("OpenCV");
        add("Power BI", "powerbi");
        add("Tableau");
        add("Excel", "ms excel", "microsoft excel");
        add("Data Analysis", "data analytics");
        add("Streamlit");
        add("Hadoop");
        add("Spark", "apache spark", "pyspark");
        add("Kafka", "apache kafka");
        // Computer science and practice
        add("Data Structures", "data structures and algorithms", "dsa");
        add("Algorithms");
        add("OOP", "object oriented programming", "object-oriented programming", "oops");
        add("Operating Systems", "operating system", "os fundamentals");
        add("Agile", "scrum");
        add("JUnit");
        add("Selenium");
        add("Postman");
        add("Figma");
        add("Jira");
        add("Android");
        add("Flutter");
        add("React Native");
        add("Cybersecurity", "cyber security");
        add("Unit Testing");
    }

    /** "C" is too short for plain word matching, so it is only recognised inside skill lists such as "Python, Java, C". */
    private static final Pattern C_IN_LIST = Pattern.compile(
            "(?:^|[,;:|\u2022/(])\\s*C(?=\\s*(?:[,;|/)]|$))", Pattern.MULTILINE);

    private SkillExtractor() {}

    /** Returns canonical skill names found in the text, in catalog order. */
    public static Set<String> extract(String text) {
        Set<String> found = new LinkedHashSet<>();
        if (text == null || text.isBlank()) return found;
        String haystack = text.toLowerCase();
        for (Entry e : ENTRIES) {
            for (Pattern p : e.patterns()) {
                if (p.matcher(haystack).find()) {
                    found.add(e.canonical());
                    break;
                }
            }
        }
        if (C_IN_LIST.matcher(text).find()) {
            found.add("C");
        }
        return found;
    }
}
