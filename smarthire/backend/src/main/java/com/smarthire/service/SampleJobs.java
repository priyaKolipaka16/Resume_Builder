package com.smarthire.service;

import com.smarthire.dto.Job;

import java.util.List;

/** Demo listings used only when no live source is available. They are NOT real openings and have no apply link. */
public final class SampleJobs {
    private SampleJobs() {}

    public static List<Job> all() {
        return List.of(
                new Job("demo-1", "Java Backend Developer (sample)", "Sample Company A", "Hyderabad",
                        "Build REST APIs with Spring Boot and MySQL. Use Git, Docker and AWS. Knowledge of microservices and JUnit is a plus.", null, null),
                new Job("demo-2", "Python Developer (sample)", "Sample Company B", "Remote",
                        "Write Python services with Flask or Django, SQL databases and Git. Experience with Docker and REST API design preferred.", null, null),
                new Job("demo-3", "Machine Learning Engineer (sample)", "Sample Company C", "Bengaluru",
                        "Train models using Python, TensorFlow or PyTorch, Pandas and NumPy. Machine learning and NLP experience required.", null, null),
                new Job("demo-4", "Full Stack Developer (sample)", "Sample Company D", "Hyderabad",
                        "React on the front end with JavaScript, HTML and CSS; Node.js, Express and MongoDB on the back end. Git and REST API experience.", null, null),
                new Job("demo-5", "Data Analyst (sample)", "Sample Company E", "Pune",
                        "Analyse data using SQL, Python, Excel and Power BI or Tableau. Data analysis and communication skills.", null, null),
                new Job("demo-6", "Cloud Engineer (sample)", "Sample Company F", "Chennai",
                        "Manage infrastructure on AWS or Azure with Docker, Kubernetes, Terraform and Linux. CI/CD and Git experience.", null, null));
    }
}
