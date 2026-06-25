package com.arbaz.practice.jobDescriptor;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
/*

*Goal:* Build a Spring Boot backend that lets a client submit a Python script for asynchronous execution. The service immediately returns a task ID, runs the script in the background, and lets the client poll for status, fetch logs, or cancel the job at any point before completion.

POST`/tasks`  - Submit a script, returns {id, status} immediately  -> Done
GET`/tasks/{id}/status`Current status of the task  --> DONE
GET`/tasks/{id}/logs`stdout/stderr captured so far  -> Done
POST`/tasks/{id}/cancel`Cancel a pending or running task
GET`/tasks/{id}`  Full task detail  -> DONE

json
{
  "id": "uuid",
  "status": "PENDING",
  "submittedAt": "2026-06-21T10:00:00Z",
  "startedAt": null,
  "finishedAt": null,
  "exitCode": null
}


Discussion :: Implement the queue based submission protocol so when the task is submitted you should not directly run it. Rather it should be put into the queue. Implement executor so that only MAX_TASKS to be configured via env. are running at a given time by the jvm. To do this use concurrency control etc.
 */
@SpringBootApplication
public class JobDescriptorApplication {

	public static void main(String[] args) {
		SpringApplication.run(JobDescriptorApplication.class, args);
	}

}
